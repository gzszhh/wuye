package com.wuye.usercenter.mapper;



import com.wuye.usercenter.domain.Owner;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface OwnerMapper {

    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "pwd", column = "pwd"),
            @Result(property = "roles", column = "roles"),
            @Result(property = "ownName", column = "own_name"),
            @Result(property = "ownSex", column = "own_sex"),
            @Result(property = "ownAge", column = "own_age"),
            @Result(property = "phone", column = "phone"),
            @Result(property = "ownCheckintime", column = "own_checkintime"),
    })

    @Insert("insert into owner(id,own_name,own_sex,own_age,phone,own_checkintime)" +
            " values (#{id},#{ownName},#{ownSex},#{ownAge},#{phone},#{ownCheckintime})")
    void add(Owner owner);

    @Select("select * from owner where id = #{id}")
    Owner findById(String id);

    @Update("update owner set own_name=#{ownName},own_sex=#{ownSex},own_age=#{ownAge},phone=#{phone},own_checkintime=#{ownCheckintime} where id=#{id}")
    void update(Owner owner);

    @Delete("delete from owner where id = #{id}")
    void DeleteById(String id);


//    @Select("SELECT * FROM owner WHERE id = #{userInfo}")
//    Owner findByOwnerNum(String userInfo);

    List<Owner> paging(String id);

}
