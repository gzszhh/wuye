package com.wuye.assetmanagement.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Room {
    private String id;
    private String ownUnit;
    private String ownFloor;
    private String ownDoor;
    private String roomType;
    private String roomState;
    private String roomArea;

}
