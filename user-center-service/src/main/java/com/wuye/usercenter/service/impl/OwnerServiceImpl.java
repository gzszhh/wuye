package com.wuye.usercenter.service.impl;


import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;

import com.wuye.usercenter.domain.Owner;
import com.wuye.usercenter.domain.PageBean;
import com.wuye.usercenter.mapper.OwnerMapper;
import com.wuye.usercenter.service.OwnerService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class OwnerServiceImpl implements OwnerService {

    @Autowired
    private OwnerMapper ownerMapper;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public void add(Owner owner) {

//        添加是谁添加的
//        Map<String, Object> map = ThreadLocalUtil.get();
//        String userId = (String) map.get("id");
//        owner.setOwnRoomid(userId);

        ownerMapper.add(owner);
    }


    @Override
    public Owner findById(String id) {
        Owner c = ownerMapper.findById(id);
        return c;
    }

    @Override
    public void update(Owner owner) {
        ownerMapper.update(owner);
    }

    @Override
    public void DeleteById(String id) {
        ownerMapper.DeleteById(id);
    }


//    @Override
//    public Owner findByOwnerNum(String userInfo) {
//        Owner owner = ownerMapper.findByOwnerNum(userInfo);
//        return owner;
//    }

    @Override
    public PageBean<Owner> paging(Integer pageNum, Integer pageSize, String id) {
        //1.创建PageBean对象
        PageBean<Owner> pb = new PageBean<>();
        //2.开启分页查询,pageHelper
        PageHelper.startPage(pageNum, pageSize);
        //3.调用mapper
        List<Owner> as = ownerMapper.paging(id);
        //Page中提供了方法，可以获取PageHelper分页查询后，得到的总记录条数和当前页数据,父类调用子类方法
        Page<Owner> p = (Page<Owner>) as;
        //把数据填充到PageBean对象中
        pb.setTotal(p.getTotal());
        pb.setItems(p.getResult());
        return pb;
    }

}
