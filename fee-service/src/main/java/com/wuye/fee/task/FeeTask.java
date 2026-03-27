package com.wuye.fee.task;

import com.wuye.api.client.RoomClient;

import com.wuye.api.dto.Room;
import com.wuye.fee.domian.BillGenerateMsg;
import com.wuye.fee.domian.PropertyFee;
import com.wuye.fee.mapper.FeeMapper;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class FeeTask implements RabbitTemplate.ConfirmCallback {
    private static final Logger log = LoggerFactory.getLogger(FeeTask.class);

    @Resource
    private RabbitTemplate rabbitTemplate;

    @PostConstruct
    public void init(){
        rabbitTemplate.setConfirmCallback(this);
    }


    @Scheduled(cron = "* * 1 * * ?")
    public void generateMonthlyPropertyFee(){
        // 加日志，看控制台是否每20秒打印一次
        log.info("定时任务开始执行，当前时间：{}", System.currentTimeMillis());
        //构建消息
        LocalDate now = LocalDate.now();
        BillGenerateMsg msg = new BillGenerateMsg();
        msg.setYear(now.getYear());
        msg.setMonth(now.getMonthValue());

        // 1. 生成唯一消息ID
        String confirmId = UUID.randomUUID().toString();
        CorrelationData correlationData = new CorrelationData(confirmId);

        //2.发送到direct交换机,把msgId放入消息头（核心！消费者才能拿到）
        rabbitTemplate.convertAndSend("fee.bill.direct", "fee.bill.generate",
                msg,
                correlationData);

        System.out.println("已发送[" + msg.getYear() + "年" + msg.getMonth() + "月]账单生成消息");

    }

     @Override
     public void confirm(CorrelationData correlationData, boolean ack, String cause) {
        String msgid = correlationData.getId();
        if(ack){
            log.info("消息[{}]成功投递到MQ交换机", msgid);
        }else{
            log.error("消息[{}]投递到MQ交换机失败，原因: {]", msgid, cause);
        }
     }
}