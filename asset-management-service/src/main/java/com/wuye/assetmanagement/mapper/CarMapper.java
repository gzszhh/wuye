package com.wuye.assetmanagement.mapper;



import com.wuye.assetmanagement.domain.Parking;
import com.wuye.assetmanagement.domain.Vehicle;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface CarMapper {


    @Insert("insert into vehicle(plate_number,owner_name,owner_phone,owner_roomid,car_image,vehicle_status)" +
            " VALUES (#{plateNumber},#{ownerName},#{ownerPhone},#{ownerRoomid},#{carImage},#{vehicleStatus})")
    void addVehicle(Vehicle vehicle);

    @Update("update vehicle set owner_name=#{ownerName},owner_phone=#{ownerPhone},owner_roomid=#{ownerRoomid},car_image=#{carImage},vehicle_status=#{vehicleStatus} where plate_number=#{plateNumber}")
    void updateVehicle(Vehicle vehicle);

    @Delete("delete from vehicle where plate_number = #{plateNumber}")
    void deleteVehicle(String plateNumber);


    List<Vehicle> pagingVehicle(String plateNumber);



    @Insert("insert into parking(parking_space,parking_status,plate_number)" +
            " VALUES (#{parkingSpace},#{parkingStatus},#{plateNumber})")
    void addParking(Parking parking);

    @Update("update parking set parking_status=#{parkingStatus},plate_number=#{plateNumber} where parking_space=#{parkingSpace}")
    void updateParking(Parking parking);

    @Delete("delete from parking where parking_space = #{parkingSpace}")
    void deleteParking(String parkingSpace);


    List<Parking> pagingParking(String parkingSpace);
}
