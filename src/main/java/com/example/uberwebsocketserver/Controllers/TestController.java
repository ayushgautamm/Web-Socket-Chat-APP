package com.example.uberwebsocketserver.Controllers;

import com.example.uberwebsocketserver.Dto.ChatResponse;
import com.example.uberwebsocketserver.Dto.TestResponseDto;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller  // Changed from @RestController for WebSocket controllers
public class TestController {

    private final SimpMessagingTemplate simpMessagingTemplate;

    public TestController(SimpMessagingTemplate simpMessagingTemplate) {
        this.simpMessagingTemplate = simpMessagingTemplate;
    }

    @MessageMapping("/ping")
    @SendTo("/topic/ping")
    public TestResponseDto pingCheck(TestResponseDto message) {
        System.out.println("Received ping: " + message.getData());
        return new TestResponseDto("Received: " + message.getData());
    }

    @MessageMapping("/chat/{room}")  // ✅ Fixed: added closing brace
    @SendTo("/topic/message/{room}")
    public ChatResponse chatMessage(@DestinationVariable String room, ChatResponse request) {
        System.out.println("Chat message for room " + room + ": " + request.getMessage());
        return ChatResponse.builder()
                .name(request.getName())
                .message(request.getMessage())
                .timeStamp(String.valueOf(System.currentTimeMillis()))
                .build();
    }

    @MessageMapping("/privateMessage/{room}/{userId}")  // ✅ Fixed: added closing brace
    public void privateChatmessage(@DestinationVariable String room,
                                   @DestinationVariable String userId,
                                   ChatResponse request) {
        ChatResponse response = ChatResponse.builder()
                .name(request.getName())
                .message(request.getMessage())
                .timeStamp(String.valueOf(System.currentTimeMillis()))
                .build();

        simpMessagingTemplate.convertAndSendToUser(userId, "/queue/privateMessage/" + room, response);
    }
}