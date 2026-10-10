package com.artexhibition.repository;

import com.artexhibition.model.Conversation;
import com.artexhibition.model.Message;
import com.artexhibition.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByConversationOrderBySentAtAsc(Conversation conversation);

    @Query("SELECT COUNT(m) FROM Message m WHERE " +
           "(m.conversation.user1 = :user OR m.conversation.user2 = :user) AND " +
           "m.sender != :user AND m.readStatus = false")
    long countUnreadMessagesForUser(@Param("user") User user);
}
