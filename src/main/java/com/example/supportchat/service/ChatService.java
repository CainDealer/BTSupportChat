package com.example.supportchat.service;

import com.example.supportchat.model.ChatMessage;
import com.example.supportchat.model.MessageRequest;
import com.example.supportchat.model.Role;
import com.example.supportchat.model.Room;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class ChatService {

    private static final int MAX_LENGTH = 1000;

    private final Map<String, Room> rooms = new ConcurrentHashMap<>();
    private final Map<String, List<ChatMessage>> messages = new ConcurrentHashMap<>();

    public Room createRoom(String customerName) {
        Room room = new Room(UUID.randomUUID().toString(), customerName);
        messages.put(room.id(), new CopyOnWriteArrayList<>());
        rooms.put(room.id(), room);
        return room;
    }

    public List<Room> findRooms() {
        return List.copyOf(rooms.values());
    }

    public List<ChatMessage> findMessages(String roomId) {
        return messages.getOrDefault(roomId, List.of());
    }

    public Optional<ChatMessage> addMessage(String roomId, MessageRequest request) {
        Room room = rooms.get(roomId);
        if (room == null || request.role() == null || request.content() == null) {
            return Optional.empty();
        }
        String content = request.content().trim();
        if (content.isEmpty() || content.length() > MAX_LENGTH) {
            return Optional.empty();
        }
        String sender = request.role() == Role.AGENT ? "Nhân viên hỗ trợ" : room.customerName();
        ChatMessage message = new ChatMessage(UUID.randomUUID().toString(), roomId,
                request.role(), sender, content, Instant.now());
        messages.get(roomId).add(message);
        return Optional.of(message);
    }
}
