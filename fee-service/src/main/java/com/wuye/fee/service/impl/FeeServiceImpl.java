package com.wuye.fee.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.wuye.fee.domian.PageBean;
import com.wuye.fee.domian.PropertyFee;
import com.wuye.fee.mapper.FeeMapper;
import com.wuye.fee.service.FeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class FeeServiceImpl implements FeeService {

    @Autowired
    private FeeMapper FeeMapper;

    @Override
    public PageBean<PropertyFee> paypaging(Integer pageNum, Integer pageSize, String id) {
        //1.创建PageBean对象
        PageBean<PropertyFee> pb = new PageBean<>();
        //2.开启分页查询,pageHelper
        PageHelper.startPage(pageNum, pageSize);
        //3.调用mapper
        List<PropertyFee> as = FeeMapper.paypaging(id);
        //Page中提供了方法，可以获取PageHelper分页查询后，得到的总记录条数和当前页数据,父类调用子类方法
        Page<PropertyFee> p = (Page<PropertyFee>) as;
        //把数据填充到PageBean对象中
        pb.setTotal(p.getTotal());
        pb.setItems(p.getResult());
        return pb;
    }

    @Override
    public PageBean<PropertyFee> nopaypaging(Integer pageNum, Integer pageSize, String id) {
        //1.创建PageBean对象
        PageBean<PropertyFee> pb = new PageBean<>();
        //2.开启分页查询,pageHelper
        PageHelper.startPage(pageNum, pageSize);
        //3.调用mapper
        List<PropertyFee> as = FeeMapper.nopaypaging(id);
        //Page中提供了方法，可以获取PageHelper分页查询后，得到的总记录条数和当前页数据,父类调用子类方法
        Page<PropertyFee> p = (Page<PropertyFee>) as;
        //把数据填充到PageBean对象中
        pb.setTotal(p.getTotal());
        pb.setItems(p.getResult());
        return pb;
    }

    @Override
    public void add(List<PropertyFee> propertyFeeList) {

        for (PropertyFee propertyFee : propertyFeeList) {
            FeeMapper.add(propertyFee);
        }
    }


    @Override
    public void DeleteById(String mainid) {
        FeeMapper.DeleteById(mainid);
    }

    @Override
    public void update(PropertyFee propertyFee) {
        FeeMapper.update(propertyFee);
    }


    @Override
    public List<PropertyFee> showPropert(String userInfo) {

        return FeeMapper.showProperty(userInfo);
    }
}
