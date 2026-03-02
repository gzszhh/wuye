package com.wuye.assetmanagement.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;

import com.wuye.assetmanagement.domain.PageBean;
import com.wuye.assetmanagement.domain.Parking;
import com.wuye.assetmanagement.domain.Vehicle;
import com.wuye.assetmanagement.mapper.CarMapper;
import com.wuye.assetmanagement.service.CarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CarServiceImpl implements CarService {

    @Autowired
    private CarMapper carMapper;

    @Override
    public void addVehicle(Vehicle vehicle) {
        carMapper.addVehicle(vehicle);
    }

    @Override
    public void updateVehicle(Vehicle vehicle) {
        carMapper.updateVehicle(vehicle);
    }

    @Override
    public void deleteVehicle(String plateNumber) {
         carMapper.deleteVehicle(plateNumber);
    }

    @Override
    public PageBean<Vehicle> pagingVehicle(Integer pageNum, Integer pageSize, String plateNumber) {

        // 1. 分页参数默认值处理（避免空指针）
        if (pageNum == null || pageNum <= 0) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize <= 0) {
            pageSize = 3;
        }

        PageHelper.startPage(pageNum, pageSize);
        List<Vehicle> vehicleList = carMapper.pagingVehicle(plateNumber);
        Page<Vehicle> page = (Page<Vehicle>) vehicleList;

        PageBean<Vehicle> pageBean = new PageBean<>();
        pageBean.setTotal(page.getTotal());
        pageBean.setItems(page.getResult());

        return pageBean;
    }


    @Override
    public void addParking(Parking parking) {
        carMapper.addParking(parking);
    }

    @Override
    public void updateParking(Parking parking) {
        carMapper.updateParking(parking);
    }

    @Override
    public void deleteParking(String parkingSpace) {
         carMapper.deleteParking(parkingSpace);
    }

    @Override
    public PageBean<Parking> pagingParking(Integer pageNum, Integer pageSize, String parkingSpace) {

        // 1. 分页参数默认值处理（避免空指针）
        if (pageNum == null || pageNum <= 0) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize <= 0) {
            pageSize = 3;
        }

        PageHelper.startPage(pageNum, pageSize);
        List<Parking> parkingList = carMapper.pagingParking(parkingSpace);
        Page<Parking> page = (Page<Parking>) parkingList;

        PageBean<Parking> pageBean = new PageBean<>();
        pageBean.setTotal(page.getTotal());
        pageBean.setItems(page.getResult());
        return pageBean;
    }
}
