package com.wuye.aiintelligent.service.impl;


import com.wuye.aiintelligent.mapper.FeeMapper;
import com.wuye.aiintelligent.model.Room;
import com.wuye.aiintelligent.service.FeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FeeServiceImpl implements FeeService {

    @Autowired
    private FeeMapper feeMapper;


    @Override
    public Room getOwnerFee(String roomId) {
        return feeMapper.getOwnerFee(roomId);
    }
}
