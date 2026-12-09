package com.sprint.mission.discodeit.notification.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "notifications")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Notification implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    private UUID id;

    private Instant createdAt;

    /* 알림받을사람 아이디 */
    @Column(name = "receiver_id", nullable = false)
    private UUID receiverId;

    @Column(nullable = false)
    private String title;

    private String content;

    public Notification(UUID receiverId, String title, String content) {
        this.id = UUID.randomUUID();
        this.createdAt = Instant.now();
        this.receiverId = receiverId;
        this.title = title;
        this.content = content;
    }
}
