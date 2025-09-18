package com.kunal.chat.chat_app_backend.controllers;

import com.kunal.chat.chat_app_backend.config.AppConstants;
import com.kunal.chat.chat_app_backend.entities.Message;
import com.kunal.chat.chat_app_backend.entities.Room;
import com.kunal.chat.chat_app_backend.repositories.RoomRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/rooms") // Base URL for all room APIs
@CrossOrigin(AppConstants.FRONT_END_BASE_URL)
public class RoomController {

    private final RoomRepository roomRepository;

    public RoomController(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    /**
     * Create a new room
     * POST /api/v1/rooms
     */
    @PostMapping
    public ResponseEntity<?> createRoom(@RequestBody String roomId) {
        // If room already exists, return error
        if (roomRepository.findByRoomId(roomId) != null) {
            return ResponseEntity.badRequest().body("Room already exists");
        }

        // Create a new room and save
        Room room = new Room();
        room.setRoomId(roomId);
        Room savedRoom = roomRepository.save(room);

        return ResponseEntity.status(HttpStatus.CREATED).body(savedRoom);
    }

    /**
     * Join an existing room
     * GET /api/v1/rooms/{roomId}
     */
    @GetMapping("/{roomId}")
    public ResponseEntity<?> joinRoom(@PathVariable String roomId) {
        Room room = roomRepository.findByRoomId(roomId);

        if (room == null) {
            return ResponseEntity.badRequest().body("Room not found");
        }

        return ResponseEntity.ok(room);
    }

    /**
     * Get paginated chat messages of a room
     * GET /api/v1/rooms/{roomId}/messages?page=0&size=20
     */
    @GetMapping("/{roomId}/messages")
    public ResponseEntity<List<Message>> getMessages(
            @PathVariable String roomId,
            @RequestParam(value = "page", defaultValue = "0", required = false) int page,
            @RequestParam(value = "size", defaultValue = "20", required = false) int size
    ) {
        Room room = roomRepository.findByRoomId(roomId);

        if (room == null) {
            return ResponseEntity.badRequest().build();
        }

        List<Message> messages = room.getMessages();

        // Calculate pagination indices (from end → newest messages first)
        int start = Math.max(0, messages.size() - (page + 1) * size);
        int end = Math.min(messages.size(), start + size);

        // Slice messages list (only the requested page)
        List<Message> paginatedMessages = messages.subList(start, end);

        // Return ONLY the paginated messages
        return ResponseEntity.ok(paginatedMessages);
    }
}
