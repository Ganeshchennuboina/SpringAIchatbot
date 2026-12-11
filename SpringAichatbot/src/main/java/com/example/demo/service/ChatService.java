package com.example.demo.service;



import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import com.example.demo.entity.Conversation;
import com.example.demo.entity.Message;
import com.example.demo.repository.ConversationRepository;
import com.example.demo.repository.MessageRepository;

@Service
public class ChatService {

    private final ChatClient chatClient;
    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;

    public ChatService(
            ChatClient.Builder builder,
            ConversationRepository conversationRepository,
            MessageRepository messageRepository) {

        this.chatClient = builder.build();
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
    }

    public String askGemini(String message) {

        // Create conversation
        Conversation conversation = new Conversation();
        conversation.setTitle(message);
        conversation = conversationRepository.save(conversation);

        // Save user message
        Message userMessage = new Message();
        userMessage.setSender("USER");
        userMessage.setContent(message);
        userMessage.setConversation(conversation);

        messageRepository.save(userMessage);

        // Get Gemini response
        String answer = chatClient.prompt()
                .user(message)
                .call()
                .content();

        // Save bot response
        Message botMessage = new Message();
        botMessage.setSender("BOT");
        botMessage.setContent(answer);
        botMessage.setConversation(conversation);

        messageRepository.save(botMessage);

        return answer;
    }
}
