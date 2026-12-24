package com.example.supportchat.model;

import java.time.Instant;

public record ChatMessage(String id, String roomId, Role role, String sender, String content, Instant sentAt) {
}
