package com.sprint.mission.discodeit.message.domain;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageAttachmentsRepository extends JpaRepository<MessageAttachments, UUID> {

  List<MessageAttachments> findAllByMessageId(UUID messageId);

  void deleteAllByMessageId(UUID messageId);
}
