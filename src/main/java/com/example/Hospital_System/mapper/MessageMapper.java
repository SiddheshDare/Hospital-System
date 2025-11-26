package com.example.Hospital_System.mapper;

import com.example.Hospital_System.dto.MessageDto;
import com.example.Hospital_System.model.Message;
import com.example.Hospital_System.model.User;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MessageMapper {

    public Message toEntity(MessageDto dto, User sender, User receiver) {
        Message m = new Message();
        m.setSender(sender);
        m.setReceiver(receiver);
        m.setContent(dto.getContent());
        return m;
    }

    public MessageDto toDto(Message m) {
        MessageDto dto = new MessageDto();
        dto.setMessageId(m.getMessageId());
        // Adjust getId() if your User id accessor differs (e.g., getUserId())
        dto.setSenderId(m.getSender().getUserId());
        dto.setReceiverId(m.getReceiver().getUserId());
        dto.setContent(m.getContent());
        dto.setTimeStamp(m.getTimeStamp());
        return dto;
    }

    public List<MessageDto> toDtoList(List<Message> messages) {
        return messages.stream().map(this::toDto).toList();
    }
}