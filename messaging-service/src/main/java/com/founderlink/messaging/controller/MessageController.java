//package com.founderlink.messaging.controller;
//
//import com.founderlink.messaging.dto.MessageRequest;
//import com.founderlink.messaging.dto.MessageResponse;
//import com.founderlink.messaging.service.MessageService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/messages")
//public class MessageController {
//
//    @Autowired
//    private MessageService messageService;
//
//    // Send message
//    @PostMapping
//    public ResponseEntity<MessageResponse> sendMessage(
//            @RequestBody MessageRequest request) {
//        return ResponseEntity.ok(messageService.sendMessage(request));
//    }
//
//    // Get conversation between two users
//    @GetMapping("/conversation")
//    public ResponseEntity<List<MessageResponse>> getConversation(
//            @RequestParam Long senderId,
//            @RequestParam Long receiverId) {
//        return ResponseEntity.ok(messageService.getConversation(senderId, receiverId));
//    }
//
//    // Get sent messages
//    @GetMapping("/sent/{senderId}")
//    public ResponseEntity<List<MessageResponse>> getSentMessages(
//            @PathVariable Long senderId) {
//        return ResponseEntity.ok(messageService.getSentMessages(senderId));
//    }
//
//    // Get received messages
//    @GetMapping("/received/{receiverId}")
//    public ResponseEntity<List<MessageResponse>> getReceivedMessages(
//            @PathVariable Long receiverId) {
//        return ResponseEntity.ok(messageService.getReceivedMessages(receiverId));
//    }
//
//    // Get all messages
//    @GetMapping
//    public ResponseEntity<List<MessageResponse>> getAllMessages() {
//        return ResponseEntity.ok(messageService.getAllMessages());
//    }
//}


package com.founderlink.messaging.controller;

import com.founderlink.messaging.dto.MessageRequest;
import com.founderlink.messaging.dto.MessageResponse;
import com.founderlink.messaging.service.MessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/messages")
@Tag(name = "Messaging",
    description = "APIs for communication between users")
@SecurityRequirement(name = "Bearer Authentication")
public class MessageController {

    @Autowired
    private MessageService messageService;

    @Operation(
        summary = "Send message",
        description = "Send message between users. " +
            "Sender and receiver must be different."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200",
            description = "✅ Message sent"),
        @ApiResponse(responseCode = "400",
            description = "❌ Invalid input")
    })
    @PostMapping
    public ResponseEntity<MessageResponse> sendMessage(
            @Parameter(description = "Message details",
                required = true)
            @RequestBody MessageRequest request) {
        return ResponseEntity.ok(messageService.sendMessage(request));
    }

    @Operation(
        summary = "Get conversation",
        description = "Get full chat history between two users"
    )
    @ApiResponse(responseCode = "200",
        description = "✅ Conversation history")
    @GetMapping("/conversation")
    public ResponseEntity<List<MessageResponse>> getConversation(
            @Parameter(description = "Sender ID", required = true)
            @RequestParam Long senderId,
            @Parameter(description = "Receiver ID", required = true)
            @RequestParam Long receiverId) {
        return ResponseEntity.ok(
            messageService.getConversation(senderId, receiverId));
    }

    @Operation(
        summary = "Get sent messages",
        description = "Get all messages sent by user"
    )
    @ApiResponse(responseCode = "200",
        description = "✅ List of sent messages")
    @GetMapping("/sent/{senderId}")
    public ResponseEntity<List<MessageResponse>> getSentMessages(
            @Parameter(description = "Sender ID", required = true)
            @PathVariable Long senderId) {
        return ResponseEntity.ok(
            messageService.getSentMessages(senderId));
    }

    @Operation(
        summary = "Get received messages",
        description = "Get all messages received by user"
    )
    @ApiResponse(responseCode = "200",
        description = "✅ List of received messages")
    @GetMapping("/received/{receiverId}")
    public ResponseEntity<List<MessageResponse>> getReceivedMessages(
            @Parameter(description = "Receiver ID", required = true)
            @PathVariable Long receiverId) {
        return ResponseEntity.ok(
            messageService.getReceivedMessages(receiverId));
    }

    @Operation(
        summary = "Get all messages",
        description = "Get all messages in system"
    )
    @ApiResponse(responseCode = "200",
        description = "✅ List of all messages")
    @GetMapping
    public ResponseEntity<List<MessageResponse>> getAllMessages() {
        return ResponseEntity.ok(messageService.getAllMessages());
    }
}