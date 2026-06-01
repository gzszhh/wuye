package com.wuye.assetmanagement.controller;


import com.wuye.api.dto.Result;

import com.wuye.assetmanagement.domain.PageBean;
import com.wuye.assetmanagement.domain.Parking;
import com.wuye.assetmanagement.domain.Vehicle;
import com.wuye.assetmanagement.service.CarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


@RequestMapping("/car")
@RestController
public class CarController {

    @Autowired
    private CarService carService;

    @PostMapping("/addVehicle")
    public Result addVehicle(@RequestBody Vehicle vehicle) {
        carService.addVehicle(vehicle);
        return Result.success();
    }


    @PutMapping("/updateVehicle")
    public Result updateVehicle(@RequestBody @Validated Vehicle vehicle) {
        carService.updateVehicle(vehicle);
        return Result.success();
    }

    @DeleteMapping("/deleteVehicle")
    public Result deleteVehicle(String plateNumber){
        carService.deleteVehicle(plateNumber);
        return Result.success();
    }

    //列表
    @GetMapping("/pagingVehicle")
    public Result<PageBean<Vehicle>> pagingVehicle(
            Integer pageNum,
            Integer pageSize,
            @RequestParam(required = false) String plateNumber       //可以不写入的，比如全部信息，模糊查询
    ) {
        PageBean<Vehicle> pb = carService.pagingVehicle(pageNum,pageSize,plateNumber);
        return Result.success(pb);
    }



    @PostMapping("/addParking")
    public Result addParking(@RequestBody Parking parking) {
        carService.addParking(parking);
        return Result.success();
    }


    @PutMapping("/updateParking")
    public Result updateParking(@RequestBody @Validated Parking parking) {
        carService.updateParking(parking);
        return Result.success();
    }

    @DeleteMapping("/deleteParking")
    public Result deleteParking(String parkingSpace){
        carService.deleteParking(parkingSpace);
        return Result.success();
    }

    //列表
    @GetMapping("/pagingParking")
    public Result<PageBean<Parking>> pagingParking(
            Integer pageNum,
            Integer pageSize,
            @RequestParam(required = false) String parkingSpace       //可以不写入的，比如全部信息，模糊查询
    ) {
        PageBean<Parking> pb = carService.pagingParking(pageNum,pageSize,parkingSpace);
        return Result.success(pb);
    }


}
