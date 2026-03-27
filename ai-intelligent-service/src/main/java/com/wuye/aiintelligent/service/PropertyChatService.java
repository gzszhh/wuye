package com.wuye.aiintelligent.service;


import com.wuye.aiintelligent.model.ChatRequest;
import com.wuye.aiintelligent.model.ChatResponse;

/**
 * 物业对话服务接口
 * 定义了AI客服系统的核心业务方法
 */

public interface PropertyChatService {

    /**
     * 处理用户对话请求
     * 这是核心方法，接收用户消息，返回AI回复
     *
     * @param request 对话请求对象，包含会话ID、用户消息等信息
     * @return 对话响应对象，包含AI回复、状态等信息
     */
    ChatResponse chat(ChatRequest request);

    /**
     * 清除指定会话的历史记录
     * 当用户想重新开始对话时调用
     *
     * @param sessionId 会话ID
     * @return true: 清除成功, false: 会话不存在或清除失败
     */
    boolean clearHistory(String sessionId);

    /**
     * 获取会话的对话历史
     * 可选方法，用于查看对话记录
     *
     * @param sessionId 会话ID
     * @return 历史对话内容，可以是JSON字符串或特定格式
     */
    default String getHistory(String sessionId) {
        // 默认实现返回空，子类可覆盖
        return "";
    }

    /**
     * 更新会话的上下文信息
     * 可选方法，用于手动更新用户的房号、姓名等信息
     *
     * @param sessionId 会话ID
     * @param roomNumber 房号
     * @param userName 用户姓名
     * @return true: 更新成功, false: 更新失败
     */
    default boolean updateContext(String sessionId, String roomNumber, String userName) {
        // 默认实现返回false，子类可覆盖
        return false;
    }

    /**
     * 获取当前会话的业务类型
     * 可选方法，用于前端显示当前正在处理的业务
     *
     * @param sessionId 会话ID
     * @return 业务类型：fee(物业费), repair(报修), complaint(投诉), consult(咨询)
     */
    default String getCurrentBizType(String sessionId) {
        // 默认实现返回null，子类可覆盖
        return null;
    }


}
