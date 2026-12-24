package com.example.supportchat.controller;

import com.example.supportchat.model.ChatMessage;
import com.example.supportchat.model.Room;
import com.example.supportchat.service.ChatService;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    public RoomController(ChatService chatService, SimpMessagingTemplate messagingTemplate) {
        this.chatService = chatService;
        this.messagingTemplate = messagingTemplate;
    }

    @PostMapping
    public Room create(@RequestBody Map<String, String> body) {
        String name = body.getOrDefault("name", "").trim();
        if (name.isEmpty() || name.length() > 50) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        Room room = chatService.createRoom(name);
        messagingTemplate.convertAndSend("/topic/rooms", room);
        return room;
    }

    @GetMapping
    public List<Room> rooms() {
        return chatService.findRooms();
    }

    @GetMapping("/{roomId}/messages")
    public List<ChatMessage> messages(@PathVariable String roomId) {
        return chatService.findMessages(roomId);
    }
}
