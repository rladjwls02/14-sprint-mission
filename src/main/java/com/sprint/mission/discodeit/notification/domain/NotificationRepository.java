package com.sprint.mission.discodeit.notification.domain;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    /* 정렬떄문에 jpql사용 */
    @Query("SELECT N FROM Notification N WHERE N.receiverId = :receiverId ORDER BY N.createdAt DESC")
    List<Notification> findAllByReceiverId(@Param("receiverId") UUID receiverId);

    boolean existsByIdAndReceiverId(UUID id, UUID receiverId);
}
