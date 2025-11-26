package com.example.Hospital_System.service;

import com.example.Hospital_System.dto.MessageDto;
import com.example.Hospital_System.exception.BadRequestException;
import com.example.Hospital_System.exception.ResourceNotFoundException;
import com.example.Hospital_System.mapper.MessageMapper;
import com.example.Hospital_System.model.Message;
import com.example.Hospital_System.model.User;
import com.example.Hospital_System.repository.MessageRepository;
import com.example.Hospital_System.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final MessageMapper messageMapper;

    @Transactional
    public MessageDto sendMessage(MessageDto request) {
        User sender = userRepository.findById(request.getSenderId())
                .orElseThrow(() -> new ResourceNotFoundException("Sender not found: id=" + request.getSenderId()));
        User receiver = userRepository.findById(request.getReceiverId())
                .orElseThrow(() -> new ResourceNotFoundException("Receiver not found: id=" + request.getReceiverId()));

        ensureDoctorPatientPair(sender, receiver);

        Message message = messageMapper.toEntity(request, sender, receiver);

        try {
            Message saved = messageRepository.save(message);
            log.info("Message sent: id={}, from={} to={}", saved.getMessageId(), request.getSenderId(), request.getReceiverId());
            return messageMapper.toDto(saved);
        } catch (DataIntegrityViolationException ex) {
            log.warn("Constraint violation while sending message: {}", ex.getMessage());
            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public List<MessageDto> getConversation(Long userAId, Long userBId) {
        boolean aExists = userRepository.existsById(userAId);
        boolean bExists = userRepository.existsById(userBId);
        if (!aExists || !bExists) {
            throw new ResourceNotFoundException("One or both users not found: userA=" + userAId + ", userB=" + userBId);
        }

        log.info("Fetching conversation between users {} and {}", userAId, userBId);

        return messageMapper.toDtoList(messageRepository.findConversation(userAId, userBId));
    }

    private void ensureDoctorPatientPair(User a, User b) {
        String roleA = String.valueOf(getRoleValue(a));
        String roleB = String.valueOf(getRoleValue(b));

        boolean doctorPatient =
                (equalsIgnoreCase(roleA, "DOCTOR") && equalsIgnoreCase(roleB, "PATIENT")) ||
                        (equalsIgnoreCase(roleA, "PATIENT") && equalsIgnoreCase(roleB, "DOCTOR"));

        if (!doctorPatient) {
            throw new BadRequestException("Messaging is restricted to doctor-patient pairs");
        }
    }

    private Object getRoleValue(User u) {
        try {
            return u.getClass().getMethod("getRole").invoke(u);
        } catch (ReflectiveOperationException e1) {
            try {
                return u.getClass().getMethod("getRoles").invoke(u);
            } catch (ReflectiveOperationException e2) {
                return null;
            }
        }
    }

    private boolean equalsIgnoreCase(Object value, String expected) {
        return value != null && value.toString().equalsIgnoreCase(expected);
    }
}