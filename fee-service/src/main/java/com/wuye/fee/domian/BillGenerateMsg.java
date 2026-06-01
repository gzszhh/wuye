package com.wuye.fee.domian;

import lombok.Data;

import java.io.Serializable;

@Data
public class BillGenerateMsg implements Serializable {

    private static final long serialVersionUID = 1L;
    private Integer year;
    private Integer month;
}
