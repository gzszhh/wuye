package com.wuye.fee.consumer;


import com.rabbitmq.client.Channel;
import org.springframework.amqp.rabbit.annotation.*;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.amqp.core.Message;
import org.springframework.messaging.handler.annotation.Header;


import com.wuye.api.client.RoomClient;
import com.wuye.fee.domian.BillGenerateMsg;
import com.wuye.fee.domian.PropertyFee;
import com.wuye.fee.mapper.FeeMapper;
import com.wuye.fee.task.FeeTask;
import com.wuye.api.dto.Room;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class BillGenerateConsumer {
    private static final Logger log = LoggerFactory.getLogger(FeeTask.class);

    @Autowired
    private RoomClient roomClient;
    @Autowired
    private FeeMapper feeMapper;
    @Autowired
    private RedisTemplate<String, String> redisTemplate;

        @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "fee.bill.generate.queue", durable = "true",
                    arguments = @Argument(name = "x-queue-mode",value = "lazy")
            ),
            exchange = @Exchange(name = "fee.bill.direct", type = "direct"),
            key = "fee.bill.generate"
    ))
        
    @Transactional(rollbackFor = Exception.class)
    public void consumeBillGenerateMsg(BillGenerateMsg msg,
                                       Message message,
                                       Channel channel,
                                       @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag)
            throws Exception {

        Integer year = msg.getYear();
        Integer month = msg.getMonth();

//            // 1. 获取消息唯一ID（从生产者放入的消息头中取）,手动
//            String msgId = (String) message.getMessageProperties().getHeaders().get("msgId");
//            if (msgId == null) {
//                log.error("消息无唯一ID，拒绝处理");
//                channel.basicNack(deliveryTag, false, false); // 不重试，避免脏数据
//                return;
//            }

            // 3. 恢复并修正：获取转换器自动生成的messageId（核心幂等）
            String msgId = message.getMessageProperties().getMessageId();
            if (msgId == null) {
                log.error("消息无唯一ID，拒绝处理");
                channel.basicNack(deliveryTag, false, false);
                return;
            }

            log.info("开始生成[{}年{}月]物业费消息，消息ID：{}", year, month, msgId);

            // 2. 幂等校验：Redis判断是否已处理（核心！避免重复消费）
            String redisKey = "bill:processed:" + msgId;
            if (Boolean.TRUE.equals(redisTemplate.hasKey(redisKey))) {
                log.info("消息[{}]已处理，直接确认", msgId);
                channel.basicAck(deliveryTag, false);
                return;
            }

        try {
            List<Room> roomlist = roomClient.getRoomList();
            log.info("获取到房间列表数量：{}", roomlist.size()); // 验证是否拿到数据

            int grosscost = 200;
            String paystate = "未支付";

            for(Room room : roomlist){
                PropertyFee fee = new PropertyFee();
                fee.setId(room.getId());
                fee.setGrosscost(grosscost);
                fee.setPaystate(paystate);

                feeMapper.addMonthFee(fee);

                log.info("为房间{}添加{}年{}月物业费成功", room.getId(), year, month);
            }

            // 3. 所有房间处理完成后，再确认消息（核心！避免部分成功）
            channel.basicAck(deliveryTag, false);
            // 4. 标记消息为已处理，存入Redis（7天过期，避免内存溢出）
            redisTemplate.opsForValue().set(redisKey, "1", 7, TimeUnit.DAYS);
            log.info("消息[{}]：{}年{}月物业费全部生成成功", year, month, msgId);

        } catch (org.springframework.dao.DuplicateKeyException e) {
            // 8. 新增：捕获数据库唯一约束异常（重复插入）
            log.error("消息[{}]重复消费，数据库唯一约束触发", msgId, e);
            redisTemplate.opsForValue().set(redisKey, "1", 7, TimeUnit.DAYS);
            channel.basicAck(deliveryTag, false); // 直接确认，不重试
        } catch (Exception e) {
            log.error("消息[{}]：{}年{}月物业费生成失败", year, month, e, msgId);
            // 5. 处理失败，重新入队重试（配合listener.retry配置）
            channel.basicNack(deliveryTag, false, true);
            // 抛出异常触发事务回滚
            throw e;
        }

    }
}
