package com.example.Hospital_System.service;

import com.example.Hospital_System.dto.MessageDto;
import com.example.Hospital_System.exception.BadRequestException;
import com.example.Hospital_System.exception.ResourceNotFoundException;
import com.example.Hospital_System.mapper.MessageMapper;
import com.example.Hospital_System.model.Message;
import com.example.Hospital_System.model.Role;
import com.example.Hospital_System.model.User;
import com.example.Hospital_System.repository.MessageRepository;
import com.example.Hospital_System.repository.UserRepository;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MessageServiceTest {

    @Mock
    MessageRepository messageRepository;

    @Mock
    UserRepository userRepository;

    @Mock
    MessageMapper messageMapper;

    @InjectMocks
    MessageService service;

    // Helper: provide getRole() with the same return type as the domain model
    static class RoleAwareUser extends User {
        private final Role role;
        RoleAwareUser(Role role) { this.role = role; }
        @Override
        public Role getRole() { return role; }
    }

    private MessageDto req(long senderId, long receiverId, String content) {
        MessageDto dto = new MessageDto();
        dto.setSenderId(senderId);
        dto.setReceiverId(receiverId);
        dto.setContent(content);
        return dto;
    }

    @Nested
    class SendMessage {

        @Test
        void sendMessage_shouldReturnDto_whenDoctorSendsToPatient() {
            long doctorId = 1L, patientId = 2L;
            var doctor = new RoleAwareUser(Role.DOCTOR);
            var patient = new RoleAwareUser(Role.PATIENT);

            when(userRepository.findById(doctorId)).thenReturn(Optional.of(doctor));
            when(userRepository.findById(patientId)).thenReturn(Optional.of(patient));

            Message toSave = new Message();
            when(messageMapper.toEntity(any(MessageDto.class), eq(doctor), eq(patient))).thenReturn(toSave);

            Message saved = new Message();
            when(messageRepository.save(toSave)).thenReturn(saved);

            MessageDto outDto = new MessageDto();
            outDto.setMessageId(100L);
            outDto.setSenderId(doctorId);
            outDto.setReceiverId(patientId);
            outDto.setContent("hi");
            when(messageMapper.toDto(saved)).thenReturn(outDto);

            MessageDto result = service.sendMessage(req(doctorId, patientId, "hi"));

            assertThat(result.getMessageId()).isEqualTo(100L);
            verify(messageMapper).toEntity(any(MessageDto.class), eq(doctor), eq(patient));
            verify(messageRepository).save(toSave);
            verify(messageMapper).toDto(saved);
        }

        @Test
        void sendMessage_shouldReturnDto_whenPatientSendsToDoctor() {
            long doctorId = 11L, patientId = 22L;
            var doctor = new RoleAwareUser(Role.DOCTOR);
            var patient = new RoleAwareUser(Role.PATIENT);

            when(userRepository.findById(patientId)).thenReturn(Optional.of(patient));
            when(userRepository.findById(doctorId)).thenReturn(Optional.of(doctor));

            Message toSave = new Message();
            when(messageMapper.toEntity(any(MessageDto.class), eq(patient), eq(doctor))).thenReturn(toSave);

            Message saved = new Message();
            when(messageRepository.save(toSave)).thenReturn(saved);
            when(messageMapper.toDto(saved)).thenReturn(new MessageDto());

            MessageDto result = service.sendMessage(req(patientId, doctorId, "hello"));
            assertThat(result).isNotNull();
        }

        @Test
        void sendMessage_shouldThrowResourceNotFound_whenSenderNotFound() {
            long missingId = 99L, otherId = 2L;
            when(userRepository.findById(missingId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.sendMessage(req(missingId, otherId, "x")))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Sender not found");

            verifyNoInteractions(messageMapper, messageRepository);
        }

        @Test
        void sendMessage_shouldThrowResourceNotFound_whenReceiverNotFound() {
            long senderId = 1L, missingId = 999L;
            when(userRepository.findById(senderId)).thenReturn(Optional.of(new RoleAwareUser(Role.DOCTOR)));
            when(userRepository.findById(missingId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.sendMessage(req(senderId, missingId, "x")))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Receiver not found");

            verifyNoInteractions(messageMapper, messageRepository);
        }

        @Test
        void sendMessage_shouldThrowBadRequest_whenRolesAreBothDoctor() {
            long a = 1L, b = 2L;
            when(userRepository.findById(a)).thenReturn(Optional.of(new RoleAwareUser(Role.DOCTOR)));
            when(userRepository.findById(b)).thenReturn(Optional.of(new RoleAwareUser(Role.DOCTOR)));

            assertThatThrownBy(() -> service.sendMessage(req(a, b, "x")))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessageContaining("restricted");

            verifyNoInteractions(messageMapper, messageRepository);
        }

        @Test
        void sendMessage_shouldThrowBadRequest_whenRolesAreBothPatient() {
            long a = 1L, b = 2L;
            when(userRepository.findById(a)).thenReturn(Optional.of(new RoleAwareUser(Role.PATIENT)));
            when(userRepository.findById(b)).thenReturn(Optional.of(new RoleAwareUser(Role.PATIENT)));

            assertThatThrownBy(() -> service.sendMessage(req(a, b, "x")))
                    .isInstanceOf(BadRequestException.class);

            verifyNoInteractions(messageMapper, messageRepository);
        }

        @Test
        void sendMessage_shouldThrowBadRequest_whenSenderEqualsReceiver() {
            long same = 7L;
            var user = new RoleAwareUser(Role.DOCTOR);
            when(userRepository.findById(same)).thenReturn(Optional.of(user));

            assertThatThrownBy(() -> service.sendMessage(req(same, same, "self")))
                    .isInstanceOf(BadRequestException.class);

            verifyNoInteractions(messageMapper, messageRepository);
        }

        @Test
        void sendMessage_shouldPropagateDataIntegrityViolation_whenRepositoryThrows() {
            long doctorId = 1L, patientId = 2L;
            var doctor = new RoleAwareUser(Role.DOCTOR);
            var patient = new RoleAwareUser(Role.PATIENT);

            when(userRepository.findById(doctorId)).thenReturn(Optional.of(doctor));
            when(userRepository.findById(patientId)).thenReturn(Optional.of(patient));

            Message toSave = new Message();
            when(messageMapper.toEntity(any(MessageDto.class), eq(doctor), eq(patient))).thenReturn(toSave);

            when(messageRepository.save(toSave)).thenThrow(new DataIntegrityViolationException("FK violation"));

            assertThatThrownBy(() -> service.sendMessage(req(doctorId, patientId, "x")))
                    .isInstanceOf(DataIntegrityViolationException.class);

            verify(messageRepository).save(toSave);
        }
    }

    @Nested
    class GetConversation {

        @Test
        void getConversation_shouldReturnDtos_whenUsersExistAndMessagesPresent() {
            long a = 1L, b = 2L;
            when(userRepository.existsById(a)).thenReturn(true);
            when(userRepository.existsById(b)).thenReturn(true);

            Message m1 = new Message();
            Message m2 = new Message();
            when(messageRepository.findConversation(a, b)).thenReturn(List.of(m1, m2));

            MessageDto d1 = new MessageDto(); d1.setContent("A->B");
            MessageDto d2 = new MessageDto(); d2.setContent("B->A");
            when(messageMapper.toDtoList(List.of(m1, m2))).thenReturn(List.of(d1, d2));

            var out = service.getConversation(a, b);
            assertThat(out).extracting(MessageDto::getContent).containsExactly("A->B", "B->A");
        }

        @Test
        void getConversation_shouldReturnEmptyList_whenUsersExistAndNoMessages() {
            long a = 1L, b = 2L;
            when(userRepository.existsById(a)).thenReturn(true);
            when(userRepository.existsById(b)).thenReturn(true);

            when(messageRepository.findConversation(a, b)).thenReturn(List.of());
            when(messageMapper.toDtoList(List.of())).thenReturn(List.of());

            var out = service.getConversation(a, b);
            assertThat(out).isEmpty();
        }

        @Test
        void getConversation_shouldThrowResourceNotFound_whenUserANotFound() {
            long a = 1L, b = 2L;
            when(userRepository.existsById(a)).thenReturn(false);
            when(userRepository.existsById(b)).thenReturn(true);

            assertThatThrownBy(() -> service.getConversation(a, b))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("One or both users not found");

            verifyNoInteractions(messageRepository, messageMapper);
        }

        @Test
        void getConversation_shouldThrowResourceNotFound_whenUserBNotFound() {
            long a = 1L, b = 2L;
            when(userRepository.existsById(a)).thenReturn(true);
            when(userRepository.existsById(b)).thenReturn(false);

            assertThatThrownBy(() -> service.getConversation(a, b))
                    .isInstanceOf(ResourceNotFoundException.class);

            verifyNoInteractions(messageRepository, messageMapper);
        }
    }
}