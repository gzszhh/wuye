package com.wuye.fee.mapper;


import com.wuye.fee.domian.PaymentReportVO;
import com.wuye.fee.domian.PropertyFee;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface FeeMapper {

    @Results({
            @Result(property = "mainid", column = "mainid"),
            @Result(property = "id", column = "id"),
            @Result(property = "grosscost", column = "grosscost"),
            @Result(property = "paystate", column = "paystate"),
            @Result(property = "ctime", column = "ctime"),
            @Result(property = "etime", column = "etime"),
            @Result(property = "managementcost", column = "managementcost"),
            @Result(property = "watercost", column = "watercost"),
            @Result(property = "electriccost", column = "electriccost"),
    })


    List<PropertyFee> paypaging(String id);

    List<PropertyFee> nopaypaging(String id);

    @Insert("insert into propertyfee(id,grosscost,paystate,ctime,etime,managementcost,watercost,electriccost)" +
            " values (#{id},#{grosscost},#{paystate},#{ctime},#{etime},#{managementcost},#{watercost},#{electriccost})")
    void add(PropertyFee propertyFee);

    @Delete("delete from propertyfee where mainid = #{mainid}")
    void DeleteById(String mainid);

    @Update("update propertyfee set id=#{id},grosscost=#{grosscost},paystate=#{paystate},ctime=#{ctime},etime=#{etime},managementcost=#{managementcost},watercost=#{watercost},electriccost=#{electriccost} where mainid=#{mainid}")
    void update(PropertyFee propertyFee);


    @Select("select * from propertyfee where id = #{userInfo} and paystate = '未支付'")
    List<PropertyFee> showProperty(String userInfo);

    @Insert("insert into propertyfee(id,grosscost,paystate)" +
            " values (#{id},#{grosscost},#{paystate})")
    void addMonthFee(PropertyFee fee);

    List<PaymentReportVO> getPayMentStatistics(Integer year);
}
