package com.sprint.mission.discodeit.message.application.service;

import com.sprint.mission.discodeit.message.api.MessageCommandApi;
import com.sprint.mission.discodeit.message.api.MessageQueryApi;
import com.sprint.mission.discodeit.message.domain.Message;
import com.sprint.mission.discodeit.message.domain.MessageRepository;
import java.time.Instant;
import java.util.Comparator;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MessageApiService implements MessageQueryApi, MessageCommandApi {

  private final MessageRepository messageRepository;

  @Override
  @Transactional(readOnly = true)
  public Instant findLastMessageAt(UUID channelId) {
    return messageRepository.findAllByChannelId(channelId)
        .stream()
        .sorted(Comparator.comparing(Message::getCreatedAt).reversed())
        .map(Message::getCreatedAt)
        .limit(1)
        .findFirst()
        .orElse(Instant.MIN);
  }

  @Override
  @Transactional
  public void deleteAllByChannelId(UUID channelId) {
    messageRepository.deleteAllByChannelId(channelId);
  }
}
