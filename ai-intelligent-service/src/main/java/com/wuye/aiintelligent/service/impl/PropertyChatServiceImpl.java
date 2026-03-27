package com.wuye.aiintelligent.service.impl;


// ✅ 正确的导入 - 使用你创建的 model 包

import com.wuye.aiintelligent.model.ChatRequest;
import com.wuye.aiintelligent.model.ChatResponse;
import com.wuye.aiintelligent.model.PropertyContext;
import com.wuye.aiintelligent.prompts.PropertyPromptTemplates;
import com.wuye.aiintelligent.service.PropertyChatService;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.output.Response;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
// ... 其他导入
@Slf4j
@Service
public class PropertyChatServiceImpl implements PropertyChatService {

    @Autowired
    private ChatLanguageModel chatLanguageModel;

    @Autowired
    private PropertyPromptTemplates promptTemplates;

    private final Map<String, ChatMemory> sessionMemories = new ConcurrentHashMap<>();
    private final Map<String, PropertyContext> sessionContexts = new ConcurrentHashMap<>();

    @Override
    public ChatResponse chat(ChatRequest request) {
        try {
            PropertyContext context = getOrCreateContext(request);
            parseAndUpdateContext(context, request.getMessage());

            ChatMemory chatMemory = getOrCreateChatMemory(request.getSessionId());
            String userPrompt = promptTemplates.buildUserPrompt(request.getMessage(), context);

            chatMemory.add(UserMessage.from(userPrompt));
            Response<AiMessage> response = chatLanguageModel.generate(chatMemory.messages());
            String aiReply = response.content().text();
            chatMemory.add(AiMessage.from(aiReply));

            context.setLastMessage(request.getMessage());
            return ChatResponse.success(request.getSessionId(), aiReply);

        } catch (Exception e) {
            log.error("处理异常", e);
            return ChatResponse.success(request.getSessionId(), "抱歉，服务异常");
        }
    }

    private void parseAndUpdateContext(PropertyContext context, String message) {
        // 👇 修复：直接提取纯数字房号 100602
        if (context.getRoomNumber() == null) {
            // 提取 6位纯数字房号
            if (message.matches(".*\\b\\d{6}\\b.*")) {
                String roomNum = message.replaceAll("[^0-9]", "");
                context.setRoomNumber(roomNum);
                log.info("✅ 提取到房号：{}", roomNum);
            }
        }

        // 判断物业费业务
        if (message.contains("物业费") || message.contains("多少钱") || message.contains("缴费")) {
            context.setCurrentBizType("fee");
        }
    }
    private PropertyContext getOrCreateContext(ChatRequest request) {
        return sessionContexts.computeIfAbsent(request.getSessionId(), k -> {
            PropertyContext ctx = new PropertyContext();
            ctx.setSessionId(request.getSessionId());
            return ctx;
        });
    }

    private ChatMemory getOrCreateChatMemory(String sessionId) {
        return sessionMemories.computeIfAbsent(sessionId, k -> {
            MessageWindowChatMemory memory = MessageWindowChatMemory.builder()
                    .id(sessionId).maxMessages(20).build();
            memory.add(SystemMessage.from(promptTemplates.getPropertySystemPrompt()));
            return memory;
        });
    }

    @Override
    public boolean clearHistory(String sessionId) {
        sessionMemories.remove(sessionId);
        sessionContexts.remove(sessionId);
        return true;
    }
}