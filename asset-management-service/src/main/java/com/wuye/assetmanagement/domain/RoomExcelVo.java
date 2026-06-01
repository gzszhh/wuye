package com.wuye.assetmanagement.domain;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class RoomExcelVo {

    @ExcelProperty(value = "id" , index = 0)
    private String id;

    @ExcelProperty(value = "单元" , index = 1)
    private String ownUnit;

    @ExcelProperty(value = "楼层" , index = 2)
    private String ownFloor;

    @ExcelProperty(value = "门户" , index = 3)
    private String ownDoor;

    @ExcelProperty(value = "房屋类型" , index = 4)
    private String roomType;

    @ExcelProperty(value = "房屋状态" , index = 5)
    private String roomState;

    @ExcelProperty(value = "房屋面积" , index = 6)
    private String roomArea;
}
