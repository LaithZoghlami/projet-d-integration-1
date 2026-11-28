package com.mototaxi.controller;

import com.mototaxi.config.RealtimeWebSocketHandler;
import com.mototaxi.model.ChatMessage;
import com.mototaxi.model.Ride;
import com.mototaxi.repository.ChatMessageRepository;
import com.mototaxi.repository.RideRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rides/{rideId}/messages")
@CrossOrigin(origins = "*")
public class ChatController {

    private final ChatMessageRepository chatMessageRepository;
    private final RideRepository rideRepository;
    private final RealtimeWebSocketHandler realtimeWebSocketHandler;

    public ChatController(ChatMessageRepository chatMessageRepository,
                          RideRepository rideRepository,
                          RealtimeWebSocketHandler realtimeWebSocketHandler) {
        this.chatMessageRepository = chatMessageRepository;
        this.rideRepository = rideRepository;
        this.realtimeWebSocketHandler = realtimeWebSocketHandler;
    }

    @GetMapping
    public ResponseEntity<List<ChatMessage>> getMessages(@PathVariable Long rideId) {
        List<ChatMessage> messages = chatMessageRepository.findByRideIdOrderByTimestampAsc(rideId);
        return ResponseEntity.ok(messages);
    }

    @PostMapping
    public ResponseEntity<ChatMessage> sendMessage(@PathVariable Long rideId, @RequestBody Map<String, Object> payload) {
        String content = (String) payload.get("content");
        String senderName = (String) payload.getOrDefault("senderName", "Utilisateur");
        String senderRole = (String) payload.getOrDefault("senderRole", "CUSTOMER");
        Number senderIdNum = (Number) payload.getOrDefault("senderId", 1);
        Long senderId = senderIdNum.longValue();

        if (content == null || content.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        ChatMessage msg = ChatMessage.builder()
                .rideId(rideId)
                .senderId(senderId)
                .senderName(senderName)
                .senderRole(senderRole)
                .content(content.trim())
                .build();

        msg = chatMessageRepository.save(msg);

        // 1. Diffusion dans la room de la course
        realtimeWebSocketHandler.broadcastToRide(String.valueOf(rideId), "chat:message", msg);

        // 2. Diffusion directe aux sessions WebSocket du client et du chauffeur
        Ride ride = rideRepository.findById(rideId).orElse(null);
        if (ride != null) {
            if (ride.getCustomer() != null && ride.getCustomer().getId() != null) {
                realtimeWebSocketHandler.broadcastToUser(String.valueOf(ride.getCustomer().getId()), "chat:message", msg);
            }
            if (ride.getDriver() != null && ride.getDriver().getUser() != null && ride.getDriver().getUser().getId() != null) {
                realtimeWebSocketHandler.broadcastToUser(String.valueOf(ride.getDriver().getUser().getId()), "chat:message", msg);
            }
        }

        return ResponseEntity.ok(msg);
    }
}
