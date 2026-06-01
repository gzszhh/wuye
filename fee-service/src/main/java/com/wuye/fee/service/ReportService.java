package com.wuye.fee.service;



import com.wuye.fee.domian.PaymentReportVO;

import java.util.List;

public interface ReportService {
    List<PaymentReportVO> getPayMentStatistics(Integer year);
}
