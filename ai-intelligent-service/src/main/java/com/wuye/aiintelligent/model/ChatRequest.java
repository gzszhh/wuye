package com.wuye.aiintelligent.model;


import lombok.Data;

@Data
public class ChatRequest {
    /**
     * 会话ID（前端生成，建议UUID）
     */
    private String sessionId;

    /**
     * 用户消息内容
     */
    private String message;

    /**
     * 用户姓名（可选）
     */
    private String userName;

    /**
     * 房号（可选）
     */
    private String roomNumber;

    /**
     * 联系方式（可选）
     */
    private String phoneNumber;
}