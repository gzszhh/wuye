package com.wuye.fee.service;



import com.wuye.fee.domian.PageBean;
import com.wuye.fee.domian.PropertyFee;

import java.util.List;
import java.util.Set;

public interface FeeService {

    PageBean<PropertyFee> paypaging(Integer pageNum, Integer pageSize, String id);

    PageBean<PropertyFee> nopaypaging(Integer pageNum, Integer pageSize, String id);

    void add(List<PropertyFee> propertyFeeList);

    void DeleteById(String mainid);

    void update(PropertyFee propertyFee);


    List<PropertyFee> showPropert(String userInfo);
}
