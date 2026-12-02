
package mz.gov.sespe.agent.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class LlmClient {

    private final ChatClient chatClient;

    public LlmClient(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public String chat(List<Map<String, String>> messages) {
        List<Message> springMessages = new ArrayList<>();
        for (Map<String, String> m : messages) {
            String role = m.get("role");
            String content = m.get("content");
            switch (role) {
                case "system"    -> springMessages.add(new SystemMessage(content));
                case "assistant" -> springMessages.add(new AssistantMessage(content));
                default          -> springMessages.add(new UserMessage(content));
            }
        }
        return chatClient.prompt()
                .messages(springMessages)
                .call()
                .content();
    }
}