package com.example.Hospital_System.controller;

import com.example.Hospital_System.dto.MessageDto;
import com.example.Hospital_System.service.MessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/messages")
@RequiredArgsConstructor
@Slf4j
public class MessageController {

    private final MessageService messageService;

    @PostMapping
    @PreAuthorize("hasAnyRole('DOCTOR','PATIENT')")
    public ResponseEntity<MessageDto> sendMessage(@Valid @RequestBody MessageDto request) {
        MessageDto saved = messageService.sendMessage(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(saved.getMessageId())
                .toUri();
        return ResponseEntity.created(location).body(saved);
    }

    @GetMapping("/conversation")
    @PreAuthorize("hasAnyRole('DOCTOR','PATIENT')")
    public ResponseEntity<List<MessageDto>> getConversation(
            @RequestParam Long userAId,
            @RequestParam Long userBId) {
        List<MessageDto> conversation = messageService.getConversation(userAId, userBId);
        return ResponseEntity.ok(conversation);
    }
}