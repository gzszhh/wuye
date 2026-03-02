package com.wuye.assetmanagement.service;


import com.wuye.assetmanagement.domain.PageBean;
import com.wuye.assetmanagement.domain.Parking;
import com.wuye.assetmanagement.domain.Vehicle;

public interface CarService {
    void addVehicle(Vehicle vehicle);

    void updateVehicle(Vehicle vehicle);

    void deleteVehicle(String plateNumber);

    PageBean<Vehicle> pagingVehicle(Integer pageNum, Integer pageSize, String plateNumber);

    void addParking(Parking parking);

    void updateParking(Parking parking);

    void deleteParking(String parkingSpace);

    PageBean<Parking> pagingParking(Integer pageNum, Integer pageSize, String parkingSpace);
}
