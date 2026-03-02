package com.wuye.aiintelligent.controller;



import com.wuye.aiintelligent.main.AiResponse;
import org.springframework.ai.chat.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatClient;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/ai")
public class MyController {

    private final OpenAiChatClient chatClient;

    // 会话记忆（简单版，多用户可以用 userId 区分）
    private final Map<String, String> conversationMap = new ConcurrentHashMap<>();

    public MyController(OpenAiChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping("/aitext")
    public ResponseEntity<AiResponse> generation(
            @RequestParam String userInput,
            @RequestParam(required = false) String userId  // 用来区分不同用户
    ) {
        if (userInput == null || userInput.isBlank()) {
            return ResponseEntity.badRequest().body(AiResponse.fail("输入不能为空"));
        }

        // 如果没传用户ID，就用默认ID
        String uid = userId == null ? "default_user" : userId;

        try {
            // 1. 获取历史对话
            String history = conversationMap.getOrDefault(uid, "");

            // 2. 优化后的物业提示词，更严格地限定业务范围
            String systemPrompt = """
                你是XX小区的物业AI助手，同时具备通用问答能力：
                                1. 当用户咨询本小区物业相关问题时，优先提供精准的物业信息：
                                   - 物业费：住宅1.2元/㎡/月，逾期每天按欠款的0.1%收取滞纳金
                                   - 服务范围：物业费咨询、缴费、报修、小区管理（门禁/停车/公共设施）等
                                2. 当用户咨询非物业问题时，以友好的语气正常回答通用问题
                                3. 回答必须结合历史对话，保持上下文连贯
                                4. 语气亲切、自然，符合日常交流习惯
                                """;
            //这里修改规则后，就可以显示非物业的问题，否则就只显示物业问题，还可以设置显示物业费问题

            // 3. 拼接历史 + 当前问题 → 这就是记忆的关键
            String fullPrompt = systemPrompt
                    + "\n历史对话：\n" + history
                    + "\n用户：" + userInput;

            // 4. 调用 AI
            Prompt prompt = new Prompt(fullPrompt,
                    OpenAiChatOptions.builder()
                            .withTemperature(0.7F) // 降低温度，让回答更稳定、更贴合规则
                            .build());

            ChatResponse response = chatClient.call(prompt);
            String answer = response.getResult().getOutput().getContent();

            // 5. 把本轮对话存进记忆（只保留最近3轮，避免太长）
            String newRecord = "用户：" + userInput + "\nAI：" + answer;
            String fullHistory = (history + "\n" + newRecord).trim();

            // 只保留最后 800 字符，防止溢出，同时保证上下文足够
            if (fullHistory.length() > 1000) {
                fullHistory = fullHistory.substring(fullHistory.length() - 1000);
            }
            conversationMap.put(uid, fullHistory);

            // 6. 返回结果
            return ResponseEntity.ok(AiResponse.success(answer));

        } catch (Exception e) {
            return ResponseEntity.status(500).body(AiResponse.fail("调用失败：" + e.getMessage()));
        }
    }
}