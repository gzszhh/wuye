package com.wuye.assetmanagement.mapper;



import com.wuye.assetmanagement.domain.Room;
import com.wuye.assetmanagement.domain.RoomExcelVo;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface RoomMapper {

    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "ownUnit", column = "own_unit"),
            @Result(property = "ownFloor", column = "own_floor"),
            @Result(property = "ownDoor", column = "own_door"),
            @Result(property = "roomType", column = "room_type"),
            @Result(property = "roomState", column = "room_state"),
            @Result(property = "roomArea", column = "room_area"),
    })


    @Insert("insert into room(id,own_unit,own_floor,own_door,room_type,room_state,room_area)" +
            " values (#{id},#{ownUnit},#{ownFloor},#{ownDoor},#{roomType},#{roomState},#{roomArea})")
    void add(Room room);

//    @Select("select * from room where id = #{id}")
//    Room findById(String id);

    @Update("update room set own_unit=#{ownUnit},own_floor=#{ownFloor},own_door=#{ownDoor},room_type=#{roomType},room_state=#{roomState},room_area=#{roomArea} where id=#{id}")
    void update(Room room);

    @Delete("delete from room where id = #{id}")
    void DeleteById(String id);

    List<Room> paging(String id);


    void batchInsert(List<RoomExcelVo> RoomList);

    @Select("select id from room")
    List<Room> getRoomList();
}
