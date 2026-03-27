package com.wuye.aiintelligent.controller;




import com.wuye.aiintelligent.model.ChatRequest;
import com.wuye.aiintelligent.model.ChatResponse;
import com.wuye.aiintelligent.service.PropertyChatService;
import com.wuye.aiintelligent.prompts.PropertyPromptTemplates;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/ai")
public class ChatController {

    @Autowired
    private PropertyChatService propertyChatService;

    // ✅ 1. 注入提示词工具类
    @Autowired
    private PropertyPromptTemplates promptTemplates;

    @PostMapping
    public ChatResponse chat(@RequestBody ChatRequest request) {
        return propertyChatService.chat(request);
    }

    @GetMapping("/test")
    public String test() {
        // ✅ 2. 调用注入的对象，而不是类名.static调用
        String prompt = promptTemplates.getPropertySystemPrompt();

        return """
            <html>
            ... 省略不变的HTML ...
            </html>
            """.formatted(prompt.substring(0, 300) + "..."); // 👈 这里改
    }

    // 👇 下面的代码完全不动
    @GetMapping("/health")
    public String health() {
        return "{\"status\":\"UP\",\"service\":\"property-ai\",\"promptType\":\"Java Class\"}";
    }

    @DeleteMapping("/history/{sessionId}")
    public String clearHistory(@PathVariable String sessionId) {
        propertyChatService.clearHistory(sessionId);
        return "会话已清除";
    }

    @GetMapping("/aitext")
    public String aitext(@RequestParam String userInput) {
        return "你说了: " + userInput;
    }

    @GetMapping("/chat")
    public ChatResponse chat(
            @RequestParam String message,
            @RequestParam(required = false) String sessionId) {

        if (sessionId == null || sessionId.isEmpty()) {
            sessionId = java.util.UUID.randomUUID().toString();
        }

        ChatRequest request = new ChatRequest();
        request.setSessionId(sessionId);
        request.setMessage(message);

        return propertyChatService.chat(request);
    }

    @PostMapping("/chat")
    public ChatResponse chatPost(@RequestBody ChatRequest request) {
        return propertyChatService.chat(request);
    }
}