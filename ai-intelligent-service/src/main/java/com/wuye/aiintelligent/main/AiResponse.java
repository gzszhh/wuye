package com.wuye.aiintelligent.main;

import lombok.Data;


@Data // Lombok 注解，自动生成 getter/setter
public class AiResponse {
    private Integer code;   // 业务状态码，如 200 成功，500 失败
    private String msg;     // 提示信息，如 "操作成功"、"参数错误"
    private Object answer;  // 核心数据，这里是 AI 返回的回答内容

    // 成功响应的静态方法
    public static AiResponse success(Object answer) {
        AiResponse response = new AiResponse();
        response.setCode(200);
        response.setMsg("success");
        response.setAnswer(answer);
        return response;
    }

    // 失败响应的静态方法
    public static AiResponse fail(String msg) {
        AiResponse response = new AiResponse();
        response.setCode(500);
        response.setMsg(msg);
        response.setAnswer(null);
        return response;
    }
}
