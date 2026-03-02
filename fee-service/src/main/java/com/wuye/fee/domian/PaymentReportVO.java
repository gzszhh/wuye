package com.wuye.fee.domian;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentReportVO {

    // 统计年份
    private Integer year;

    private String month;

    private Integer totalAmount;
}
