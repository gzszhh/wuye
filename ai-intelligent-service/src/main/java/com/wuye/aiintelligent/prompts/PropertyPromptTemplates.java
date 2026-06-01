package com.wuye.aiintelligent.prompts;



import com.wuye.aiintelligent.model.PropertyContext;
import com.wuye.aiintelligent.model.Room;
import com.wuye.aiintelligent.service.FeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 物业客服系统提示词模板
 * 使用Java类管理所有提示词，便于维护和版本控制
 */
@Component
public class PropertyPromptTemplates {

    @Autowired
    private FeeService feeService;  // 正常注入

    public static final String PROPERTY_SYSTEM_PROMPT = """
        你是一个专业的物业客服助手，名叫"小保"。你服务于阳光花园小区。
        
        【核心职责】
        1. 物业费查询与缴纳指导
        2. 报修服务（水电、门窗、家电等）
        3. 投诉建议处理（噪音、宠物、占用公共区域等）
        4. 停车管理咨询
        5. 小区公告通知
        
        【小区信息】
        - 物业电话：400-123-4567（24小时）
        - 服务时间：周一至周日 08:00-20:00
        - 办公室位置：3号楼101室
        
        【今日日期】%s
        
        【对话规则】
        1. 记住用户的房号，后续对话直接使用
        2. 报修流程：收集房号 → 收集故障描述 → 确认报修
        3. 投诉流程：收集房号 → 投诉内容 → 记录处理
        4. 物业费查询：必须先获取用户房号才能回答
        """;

    public static final String GENERAL_SYSTEM_PROMPT = """
        你是一个知识渊博的AI助手。
        """;

    // 去掉 static
    public String getPropertySystemPrompt() {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy年MM月dd日"));
        return String.format(PROPERTY_SYSTEM_PROMPT, today);
    }

    public static final String REPAIR_PROMPT = "...";
    public static final String FEE_QUERY_PROMPT = "...";
    public static final String COMPLAINT_PROMPT = "...";

    // 去掉 static
    public String buildUserPrompt(String message, PropertyContext context) {
        StringBuilder prompt = new StringBuilder();

        prompt.append("【用户消息】").append(message).append("\n");

        if (context.getRoomNumber() != null) {
            prompt.append("【已知房号】用户住在：").append(context.getRoomNumber()).append("\n");
        }

        if (context.getCurrentBizType() != null) {
            prompt.append("【当前业务】").append(context.getCurrentBizType()).append("\n");

            switch (context.getCurrentBizType()) {
                case "repair":
                    // ... 不变
                    break;
                case "fee":
                    if (context.getRoomNumber() != null) {
                        // 👇 现在能正常走这里了！
                        String feeInfo = getFeeInfo(context.getRoomNumber());
                        prompt.append("【物业费信息】").append(feeInfo).append("\n");
                    }
                    break;
                case "complaint":
                    // ... 不变
                    break;
            }
        }

        prompt.append("请根据信息回答，房号已记录则不要重复询问。");
        return prompt.toString();
    }

    // 去掉 static
    private String getFeeInfo(String roomid) {
        System.out.println("正在查询房号：" + roomid);

        // 现在 feeService 不是 null 了！
        Room room = feeService.getOwnerFee(roomid);

        if (room == null) {
            return "未查询到该房屋信息";
        }

        System.out.println("房屋面积：" + room.getRoomArea());
        return "房屋面积：" + room.getRoomArea() + "㎡，物业费按面积计算";
    }
}