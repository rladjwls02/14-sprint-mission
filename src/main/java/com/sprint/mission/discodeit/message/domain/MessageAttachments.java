package com.sprint.mission.discodeit.message.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MessageAttachments {

  @Id
  private UUID id = UUID.randomUUID();

  @Column(name = "message_id", nullable = false)
  private UUID messageId;

  @Column(name = "attachment_id", nullable = false)
  private UUID attachmentId;

  public MessageAttachments(UUID messageId, UUID attachmentId) {
    this.messageId = messageId;
    this.attachmentId = attachmentId;
  }
}
