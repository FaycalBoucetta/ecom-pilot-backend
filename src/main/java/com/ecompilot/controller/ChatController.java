package com.ecompilot.controller;

import com.ecompilot.entity.ChatMessage;
import com.ecompilot.entity.User;
import com.ecompilot.repository.UserRepository;
import com.ecompilot.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;
    private final UserRepository userRepository;

    private User getCurrentUser(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @GetMapping("/conversations")
    public ResponseEntity<?> getConversations(@AuthenticationPrincipal UserDetails userDetails) {
        User currentUser = getCurrentUser(userDetails);
        List<Map<String, Object>> conversations = chatService.getConversationsForUser(currentUser.getId(), currentUser.getMerchant().getId());
        return ResponseEntity.ok(conversations);
    }

    @GetMapping("/messages/{partnerId}")
    public ResponseEntity<?> getMessages(
            @PathVariable Long partnerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @AuthenticationPrincipal UserDetails userDetails) {
        User currentUser = getCurrentUser(userDetails);
        List<ChatMessage> messages = chatService.getMessagesHistory(currentUser.getId(), partnerId, page, size);
        
        List<Map<String, Object>> response = messages.stream().map(msg -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", msg.getId().toString());
            map.put("senderId", msg.getSender().getId().toString());
            map.put("recipientId", msg.getRecipient().getId().toString());
            map.put("content", msg.getContent());
            map.put("timestamp", msg.getTimestamp().toString());
            map.put("status", msg.getStatus());
            return map;
        }).collect(Collectors.toList());

        // Reverse to have oldest first as typical in chat UI
        java.util.Collections.reverse(response);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/messages/{partnerId}/read")
    public ResponseEntity<?> markMessagesAsRead(
            @PathVariable Long partnerId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User currentUser = getCurrentUser(userDetails);
        chatService.markMessagesAsRead(currentUser.getId(), partnerId);
        return ResponseEntity.ok(Map.of("success", true));
    }
}
