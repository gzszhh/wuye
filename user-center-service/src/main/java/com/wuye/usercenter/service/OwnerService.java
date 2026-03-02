package com.wuye.usercenter.service;


import com.wuye.usercenter.domain.Owner;
import com.wuye.usercenter.domain.PageBean;

public interface OwnerService {
    void add(Owner owner);

    Owner findById(String id);

    void update(Owner owner);

    void DeleteById(String id);

//    Owner findByOwnerNum(String userInfo);

    //条件分页
    PageBean<Owner> paging(Integer pageNum, Integer pageSize, String id);

}
