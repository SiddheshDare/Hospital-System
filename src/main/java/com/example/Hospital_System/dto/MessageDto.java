package com.example.Hospital_System.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Used both for message creation (senderId, receiverId, content)
 * and for responses (includes messageId, timeStamp).
 */
@Data
public class MessageDto {

    private Long messageId;

    @NotNull
    private Long senderId;

    @NotNull
    private Long receiverId;

    @NotBlank
    @Size(max = 2000, message = "Message content must be at most 2000 characters")
    private String content;

    private LocalDateTime timeStamp;
}