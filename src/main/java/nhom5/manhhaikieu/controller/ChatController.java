package nhom5.manhhaikieu.controller;

import nhom5.manhhaikieu.model.ChatMessage;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ChatController {

    private final SimpMessagingTemplate messagingTemplate;
    private final nhom5.manhhaikieu.service.ChatService chatService;

    // Original public chat (optional, keeping for backward compatibility if needed)
    @MessageMapping("/chat.sendMessage")
    @SendTo("/topic/public")
    public ChatMessage sendMessage(@Payload ChatMessage chatMessage) {
        return chatMessage;
    }

    @MessageMapping("/chat.addUser")
    @SendTo("/topic/public")
    public ChatMessage addUser(@Payload ChatMessage chatMessage,
            SimpMessageHeaderAccessor headerAccessor) {
        // Add username in web socket session
        headerAccessor.getSessionAttributes().put("username", chatMessage.getSender());
        return chatMessage;
    }

    // 1. User sends message to Admin
    @MessageMapping("/chat.sendToAdmin")
    public void sendToAdmin(@Payload ChatMessage chatMessage) {
        // Save to DB only if it's a real chat message
        if (chatMessage.getType() == ChatMessage.MessageType.CHAT) {
            chatMessage.setRecipient("ADMIN");
            chatService.save(chatMessage);
        }

        // Forward this message to the Admin's topic
        messagingTemplate.convertAndSend("/topic/admin/messages", chatMessage);
    }

    // 2. Admin replies to specific User
    @MessageMapping("/chat.replyToUser")
    public void replyToUser(@Payload ChatMessage chatMessage) {
        // Save to DB
        if (chatMessage.getType() == ChatMessage.MessageType.CHAT) {
            chatService.save(chatMessage);
        }

        // Send to specific user's queue
        messagingTemplate.convertAndSendToUser(
                chatMessage.getRecipient(),
                "/queue/reply",
                chatMessage);
    }

    @org.springframework.web.bind.annotation.GetMapping("/api/chat/history")
    @org.springframework.web.bind.annotation.ResponseBody
    public java.util.List<ChatMessage> getHistory(@org.springframework.web.bind.annotation.RequestParam String user) {
        return chatService.getUserHistory(user);
    }

    @org.springframework.web.bind.annotation.GetMapping("/api/chat/users")
    @org.springframework.web.bind.annotation.ResponseBody
    public java.util.List<String> getActiveUsers() {
        return chatService.getActiveUsers();
    }
}
