package com.example.supportchat.controller;

import com.example.supportchat.model.MessageRequest;
import com.example.supportchat.service.ChatService;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class ChatController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatController(ChatService chatService, SimpMessagingTemplate messagingTemplate) {
        this.chatService = chatService;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/chat/{roomId}")
    public void send(@DestinationVariable String roomId, MessageRequest request) {
        chatService.addMessage(roomId, request).ifPresent(message -> {
            messagingTemplate.convertAndSend("/topic/room/" + roomId, message);
            messagingTemplate.convertAndSend("/topic/messages", message);
        });
    }
}
