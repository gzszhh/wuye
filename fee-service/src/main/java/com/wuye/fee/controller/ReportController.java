package com.wuye.fee.controller;



import com.wuye.fee.domian.PaymentReportVO;
import com.wuye.fee.domian.Result;
import com.wuye.fee.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/report")
@Validated
public class ReportController {

    @Autowired
    private ReportService reportService;

    @GetMapping("/payment")
    public Result<List<PaymentReportVO>> paymentStatistics(
            @RequestParam(required = false) Integer year) {
        return Result.success(reportService.getPayMentStatistics(year));
    }
}
