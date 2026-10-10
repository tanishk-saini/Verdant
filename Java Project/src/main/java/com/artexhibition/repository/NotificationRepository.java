package com.artexhibition.repository;

import com.artexhibition.model.Notification;
import com.artexhibition.model.Role;
import com.artexhibition.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    @Query("SELECT n FROM Notification n WHERE " +
           "(n.user = :user) OR " +
           "(n.user IS NULL AND (n.targetRole IS NULL OR n.targetRole = :role)) " +
           "ORDER BY n.createdAt DESC")
    List<Notification> findForUser(@Param("user") User user, @Param("role") Role role);

    @Query("SELECT COUNT(n) FROM Notification n WHERE " +
           "((n.user = :user) OR (n.user IS NULL AND (n.targetRole IS NULL OR n.targetRole = :role))) AND " +
           "n.readStatus = false")
    long countUnreadForUser(@Param("user") User user, @Param("role") Role role);
}
