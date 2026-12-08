package com.sprint.mission.discodeit.message.domain;

import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRepository extends JpaRepository<Message, UUID> {

  List<Message> findAllByChannelId(UUID channelId);

  Slice<Message> findAllByChannelId(UUID channelId, Pageable pageable);

  void deleteAllByChannelId(UUID channelId);

  boolean existsByIdAndAuthorId(UUID id, UUID authorId);
}
