package com.wuye.assetmanagement.domain;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class Vehicle {

    private String plateNumber;

    private String ownerName;

    private String ownerPhone;

    private Integer ownerRoomid;

    private String carImage;

    private String vehicleStatus;
}
