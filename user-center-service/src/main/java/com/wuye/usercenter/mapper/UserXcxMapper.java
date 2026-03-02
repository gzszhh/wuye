package com.wuye.usercenter.mapper;


import com.wuye.usercenter.domain.UserXcx;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserXcxMapper {

    @Select("SELECT * FROM userxcx WHERE openid = #{openid}")
    UserXcx selectByOpenid(String openid);

    // 新增用户（注册）
    @Insert("INSERT INTO userxcx(openid, create_time) VALUES(#{openid}, NOW())")
    int insertUserxcx(UserXcx userxcx);


    /**
     * 新增用户（微信登录时，若用户不存在则注册）
     * @param userXcx 包含openid的用户实体
     * @return 受影响行数（1=成功，0=失败）
     */
    @Insert("INSERT INTO userxcx(openid, create_time) VALUES(#{openid}, NOW())")
    int insertUserXcx(UserXcx userXcx);

    /**
     * 根据openid更新房屋ID
     * @param openid 微信用户唯一标识
     * @param roomid 要绑定的房屋ID
     * @return 受影响行数（1=成功，0=失败）
     */
    @Update("UPDATE userxcx SET roomid = #{roomid} WHERE openid = #{openid}")
    int updateRoomidByOpenid(String openid, String roomid);

}
