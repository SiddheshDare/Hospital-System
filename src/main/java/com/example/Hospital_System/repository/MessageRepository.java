package com.example.Hospital_System.repository;

import com.example.Hospital_System.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    // Required finder
    @Query(
            value = """
            select * from messages m
            where m.sender_id = :senderId and m.receiver_id = :receiverId
            order by m.time_stamp asc
        """,
            nativeQuery = true
    )
    List<Message> findBySenderIdAndReceiverId(Long senderId, Long receiverId);

    // Convenience: full conversation (both directions) ordered by time
    @Query(
            value = """
            select * from messages m
            where (m.sender_id = :userA and m.receiver_id = :userB)
               or (m.sender_id = :userB and m.receiver_id = :userA)
            order by m.time_stamp asc
        """,
            nativeQuery = true
    )
    List<Message> findConversation(Long userA, Long userB);
}