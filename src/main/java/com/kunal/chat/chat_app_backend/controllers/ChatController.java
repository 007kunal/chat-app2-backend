package com.kunal.chat.chat_app_backend.controllers;

import com.kunal.chat.chat_app_backend.config.AppConstants;
import com.kunal.chat.chat_app_backend.controllers.payload.MessageRequest;
import com.kunal.chat.chat_app_backend.entities.Message;
import com.kunal.chat.chat_app_backend.entities.Room;
import com.kunal.chat.chat_app_backend.repositories.RoomRepository;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@CrossOrigin(AppConstants.FRONT_END_BASE_URL)
public class ChatController {

    private final RoomRepository roomRepository;

    public ChatController(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    /**
     * Handles incoming WebSocket messages on:
     *   /app/sendMessage/{roomId}
     *
     * Then broadcasts them to subscribers of:
     *   /topic/room/{roomId}
     */
    @MessageMapping("/sendMessage/{roomId}")
    @SendTo("/topic/room/{roomId}")
    public Message sendMessage(
            @DestinationVariable String roomId,
            MessageRequest request // no @RequestBody here, STOMP maps JSON automatically
    ) {
        // Find the chat room in DB
        Room room = roomRepository.findByRoomId(request.getRoomId());

        if (room == null) {
            throw new RuntimeException("Room not found: " + roomId);
        }

        // Create a new message entity
        Message message = new Message();
        message.setContent(request.getContent());
        message.setSender(request.getSender());
        message.setTimeStamp(LocalDateTime.now());

        // Save message to room history
        room.getMessages().add(message);
        roomRepository.save(room);

        // Return message → gets broadcasted to /topic/room/{roomId}
        return message;
    }
}
