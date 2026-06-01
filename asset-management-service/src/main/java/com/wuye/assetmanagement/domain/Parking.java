package com.wuye.assetmanagement.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class Parking {

    private String parkingSpace;

    private String parkingStatus;

    private String plateNumber;
}
