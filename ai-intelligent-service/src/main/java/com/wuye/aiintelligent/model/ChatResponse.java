package com.wuye.aiintelligent.model;


import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ChatResponse {
    /**
     * 会话ID
     */
    private String sessionId;

    /**
     * AI回复内容
     */
    private String reply;

    /**
     * 响应时间
     */
    private LocalDateTime timestamp;

    /**
     * 是否需要更多信息
     */
    private boolean needMoreInfo;

    /**
     * 当前业务类型
     */
    private String bizType;

    /**
     * 缺失的信息列表
     */
    private List<String> missingInfo;

    /**
     * 状态码
     */
    private Integer code;

    /**
     * 状态信息
     */
    private String message;

    public static ChatResponse success(String sessionId, String reply) {
        ChatResponse response = new ChatResponse();
        response.setSessionId(sessionId);
        response.setReply(reply);
        response.setTimestamp(LocalDateTime.now());
        response.setNeedMoreInfo(false);
        response.setCode(200);
        response.setMessage("success");
        return response;
    }

    public static ChatResponse needInfo(String sessionId, String reply, String bizType, List<String> missingInfo) {
        ChatResponse response = new ChatResponse();
        response.setSessionId(sessionId);
        response.setReply(reply);
        response.setTimestamp(LocalDateTime.now());
        response.setNeedMoreInfo(true);
        response.setBizType(bizType);
        response.setMissingInfo(missingInfo);
        response.setCode(300);
        response.setMessage("need more information");
        return response;
    }
}