package com.wuye.fee.utils;

import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

import static com.wuye.fee.utils.RedisConstants.CACHE_NULL_TTL;
import static com.wuye.fee.utils.RedisConstants.LOCK_FEE_KEY;


@Slf4j
@Component
public class CacheClient {

    private final StringRedisTemplate stringRedisTemplate;

    public CacheClient(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public void set(String key, Object value, Long time, TimeUnit unit) {
        stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(value), time, unit);
    }

    public void setWithLogicalExpire(String key, Object value, Long time, TimeUnit unit) {
        //设置逻辑过期
        RedisData redisData = new RedisData();
        redisData.setData(value);
        redisData.setExpireTime(LocalDateTime.now().plusSeconds(unit.toSeconds(time)));
        //写入redis
        stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(redisData));
    }

    public <R, ID> List<R> queryListWithPassThrough(
            String keyPrefix, ID id, Class<R> type,
            Function<ID, List<R>> dbFunction, Long time, TimeUnit unit) {

        String key = keyPrefix + id;
        // 1. 从Redis查询缓存
        String json = stringRedisTemplate.opsForValue().get(key);

        // 2. 判断是否存在有效缓存
        if (StrUtil.isNotBlank(json)) {
            // 3. 存在，反序列化为List<R>（注意用toList方法）
            return JSONUtil.toList(json, type);
        }

        // 4. 判断是否是空值缓存（避免缓存穿透）
        if (json != null) {
            // 返回空集合（而非null，避免上层判断 confusion）
            return Collections.emptyList();
        }

        // 5. 缓存不存在，查询数据库
        List<R> list = dbFunction.apply(id);

        // 6. 数据库也不存在，写入空值缓存
        if (list == null || list.isEmpty()) {
            long nullFinalTTL = getRandomTTL(CACHE_NULL_TTL, TimeUnit.MINUTES, 5);
            stringRedisTemplate.opsForValue().set(key, "", nullFinalTTL, TimeUnit.MINUTES);
            return Collections.emptyList();
        }

        // 7. 数据库存在，写入Redis缓存（序列化为JSON字符串）
        long finalTTL = getRandomTTL(time, unit, 30);
        stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(list), finalTTL, TimeUnit.SECONDS);

        // 8. 返回结果
        return list;
    }


    private static final ExecutorService CACHE_REBUILD_EXECUTOR = Executors.newFixedThreadPool(10);

    public <R, ID> R queryWithLogicalExpire(String keyPrefix, ID id, Class<R> type, Function<ID, R> dbFunction, Long time, TimeUnit unit) {
        String key = keyPrefix + id;
        //1.从redis查询缓存
        String json = stringRedisTemplate.opsForValue().get(key);
        //2.判断是否存在
        if(StrUtil.isBlank(json)){
            //3.存在，直接返回
            return null;
        }
        //4.命中，需要先把json反序列化为对象
        RedisData redisData = JSONUtil.toBean(json, RedisData.class);
        R r = JSONUtil.toBean((JSONObject) redisData.getData(), type);
        LocalDateTime expireTime = redisData.getExpireTime();
        //5.判断是否过期
        if(expireTime.isAfter(LocalDateTime.now())){
            //5.1.未过期，直接返回信息
            return r;
        }
        //5.2.已过期，需要缓存重建
        //6.缓存重建
        //6.1.获取互斥锁
        String lockKey = LOCK_FEE_KEY +id;
        boolean isLock = tryLock(lockKey);
        //6.2.判断是否获取锁成功
        if(isLock){
            //6.3.成功，开启独立线程，实现缓存重建
            CACHE_REBUILD_EXECUTOR.submit(() -> {
                try{
                    //查询数据库
                    R r1 = dbFunction.apply(id);
                    //写入redis
                    this.setWithLogicalExpire(key, r1, time, unit);
                }catch (Exception e){
                    throw new RuntimeException(e);
                }finally {
                    //释放锁
                    unlock(lockKey);
                }
            });
        }

        //6.4.返回过期的信息
        return r;
    }

    private boolean tryLock(String key){
        Boolean flag = stringRedisTemplate.opsForValue().setIfAbsent(key,"1",10,TimeUnit.SECONDS);
        return BooleanUtil.isTrue(flag);
    }

    private void unlock(String key){
        stringRedisTemplate.delete(key);
    }


    /**
     * 生成带随机偏移的TTL，避免缓存雪崩
     * @param baseTTL 基础TTL
     * @param unit 时间单位
     * @param randomRangeMinutes 随机波动范围（分钟）
     * @return 最终TTL（转成秒）
     */
    private long getRandomTTL(long baseTTL, TimeUnit unit, int randomRangeMinutes) {
        // 先把基础TTL转成秒
        long baseTTLSeconds = unit.toSeconds(baseTTL);
        // 生成 -randomRangeMinutes ~ +randomRangeMinutes 秒的随机偏移
        Random random = new Random();
        long randomOffset = random.nextInt(randomRangeMinutes * 2 + 1) - randomRangeMinutes;
        randomOffset *= 60; // 转成秒
        // 最终TTL，确保最小为60秒，避免瞬时过期
        return Math.max(baseTTLSeconds + randomOffset, 60);
    }

}
