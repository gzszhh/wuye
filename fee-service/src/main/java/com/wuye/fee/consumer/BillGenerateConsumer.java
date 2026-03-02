package com.wuye.fee.consumer;


import com.rabbitmq.client.Channel;
import org.springframework.amqp.rabbit.annotation.*;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.handler.annotation.Header;


import com.wuye.api.client.RoomClient;
import com.wuye.fee.domian.BillGenerateMsg;
import com.wuye.fee.domian.PropertyFee;
import com.wuye.fee.mapper.FeeMapper;
import com.wuye.fee.task.FeeTask;
import com.wuye.api.dto.Room;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
public class BillGenerateConsumer {
    private static final Logger log = LoggerFactory.getLogger(FeeTask.class);

    @Autowired
    private RoomClient roomClient;
    @Autowired
    private FeeMapper feeMapper;


    @RabbitListener(bindings = @QueueBinding(
            arguments = @Argument(name = "x-queue-mode",value = "lazy"),
            value = @Queue(name = "fee.bill.generate.queue", durable = "true"),
            exchange = @Exchange(name = "fee.bill.direct", type = "direct"),
            key = "fee.bill.generate"
    ))
    @Transactional(rollbackFor = Exception.class)
    public void consumeBillGenerateMsg(BillGenerateMsg msg, Message message, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long delivertTag) throws Exception {
        Integer year = msg.getYear();
        Integer month = msg.getMonth();

        System.out.println("开始生成[" + year + "年" + month + "月]物业费消息");

        try {
            List<Room> roomlist = roomClient.getRoomList();
            log.info("获取到房间列表数量：{}", roomlist.size()); // 验证是否拿到数据

            int grosscost = 200;
            String paystate = "未支付";

            for(Room room : roomlist){
                PropertyFee fee = new PropertyFee();
                fee.setId(room.getId());
                fee.setGrosscost(grosscost);
                fee.setPaystate(paystate);

                feeMapper.addMonthFee(fee);

                channel.basicAck(delivertTag, false);
                log.info("为房间{}添加物业费成功", room.getId()); // 验证单条插入
            }
        } catch (Exception e) {
            log.error("定时任务执行失败", e); // 捕获异常，避免任务中断
            channel.basicNack(delivertTag, false, true);
        }

    }
}
