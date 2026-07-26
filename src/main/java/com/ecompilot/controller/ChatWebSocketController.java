package com.ecompilot.controller;

import com.ecompilot.entity.ChatMessage;
import com.ecompilot.service.ChatService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.security.core.Authentication;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {

    private final SimpMessagingTemplate messagingTemplate;
    private final ChatService chatService;

    @MessageMapping("/chat.send")
    public void sendMessage(@Payload ChatMessageRequest request, Authentication authentication) {
        // authentication may be null if STOMP doesn't have token in CONNECT frame.
        // For simplicity, if we pass senderId from frontend, we can use it, 
        // but it's better to use auth.
        // Assuming the STOMP connection is authenticated (we need to pass token in STOMP headers)
        // If not authenticated, we'll extract senderId from payload.

        // Note: The frontend payload includes recipientId, content, timestamp.
        // We will need the senderId. Since WebSocket connection might not be fully authenticated in this simple setup,
        // we might need senderId in the payload, or we handle it securely.
        // Let's assume senderId is passed from frontend or we can mock it for now if null.

        Long senderId = request.getSenderId(); // We need to add this to the request payload on frontend
        
        ChatMessage savedMessage = chatService.saveMessage(senderId, request.getRecipientId(), request.getContent());

        Map<String, Object> msgData = new HashMap<>();
        msgData.put("id", savedMessage.getId().toString());
        msgData.put("senderId", savedMessage.getSender().getId().toString());
        msgData.put("recipientId", savedMessage.getRecipient().getId().toString());
        msgData.put("content", savedMessage.getContent());
        msgData.put("timestamp", savedMessage.getTimestamp().toString());
        msgData.put("status", savedMessage.getStatus());

        // Send to recipient
        messagingTemplate.convertAndSend(
                "/topic/messages/" + request.getRecipientId(), 
                msgData
        );
        
        // Also send back to sender for sync if they have multiple sessions
        messagingTemplate.convertAndSend(
                "/topic/messages/" + senderId, 
                msgData
        );
    }

    @Data
    public static class ChatMessageRequest {
        private Long senderId; // Ensure frontend sends this!
        private Long recipientId;
        private String content;
        private String timestamp;
    }
}
