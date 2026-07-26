package com.ecompilot.service;

import com.ecompilot.entity.ChatMessage;
import com.ecompilot.entity.User;
import com.ecompilot.repository.ChatMessageRepository;
import com.ecompilot.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;

    public List<Map<String, Object>> getConversationsForUser(Long userId, Long merchantId) {
        List<User> teamMembers = userRepository.findByMerchantIdAndIdNot(merchantId, userId);

        return teamMembers.stream().map(member -> {
            Map<String, Object> conv = new HashMap<>();
            conv.put("id", member.getId().toString());
            conv.put("name", member.getFullName());
            conv.put("role", member.getRole());
            conv.put("status", member.getAvailabilityStatus().toLowerCase());
            
            long unreadCount = chatMessageRepository.countUnreadMessages(userId, member.getId());
            conv.put("unreadCount", unreadCount);

            ChatMessage lastMsg = chatMessageRepository.findTopMessageBetweenUsers(userId, member.getId());
            if (lastMsg != null) {
                Map<String, Object> msgData = new HashMap<>();
                msgData.put("content", lastMsg.getContent());
                msgData.put("timestamp", lastMsg.getTimestamp().toString());
                conv.put("lastMessage", msgData);
            } else {
                conv.put("lastMessage", null);
            }

            return conv;
        }).collect(Collectors.toList());
    }

    public List<ChatMessage> getMessagesHistory(Long userId, Long partnerId, int page, int size) {
        return chatMessageRepository.findMessagesBetweenUsers(userId, partnerId, PageRequest.of(page, size)).getContent();
    }

    @Transactional
    public ChatMessage saveMessage(Long senderId, Long recipientId, String content) {
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new RuntimeException("Sender not found"));
        User recipient = userRepository.findById(recipientId)
                .orElseThrow(() -> new RuntimeException("Recipient not found"));

        ChatMessage message = ChatMessage.builder()
                .sender(sender)
                .recipient(recipient)
                .content(content)
                .status("sent")
                .build();

        return chatMessageRepository.save(message);
    }

    @Transactional
    public void markMessagesAsRead(Long userId, Long partnerId) {
        List<ChatMessage> unread = chatMessageRepository.findUnreadMessagesFromPartner(userId, partnerId);
        for (ChatMessage msg : unread) {
            msg.setStatus("read");
        }
        chatMessageRepository.saveAll(unread);
    }
}
