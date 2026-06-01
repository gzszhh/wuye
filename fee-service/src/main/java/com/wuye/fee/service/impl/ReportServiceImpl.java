package com.wuye.fee.service.impl;




import com.wuye.fee.domian.PaymentReportVO;
import com.wuye.fee.mapper.FeeMapper;
import com.wuye.fee.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Year;
import java.util.List;

@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private FeeMapper feeMapper;

    @Override
    public List<PaymentReportVO> getPayMentStatistics(Integer year) {
        if (year == null) {
            year = Year.now().getValue();
        }
        return feeMapper.getPayMentStatistics(year);
    }
}
