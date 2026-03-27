package com.wuye.aiintelligent.mapper;

import com.wuye.aiintelligent.model.Room;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface FeeMapper {
    // 你的房号是 id 字段，所以用 selectById
    @Select("SELECT * FROM room WHERE id = #{roomid}")
    Room getOwnerFee(String roomid);
}
