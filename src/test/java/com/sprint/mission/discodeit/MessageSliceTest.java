package com.sprint.mission.discodeit;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.sprint.mission.discodeit.message.domain.Message;
import com.sprint.mission.discodeit.message.domain.MessageRepository;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@DataJpaTest
@EnableJpaAuditing
public class MessageSliceTest {
  @Autowired
  private MessageRepository messageRepository;

  private UUID channelId;
  private UUID authorId;

  @BeforeEach
  void setUp() {
    channelId = UUID.randomUUID();
    authorId = UUID.randomUUID();
  }

  @Test
  @DisplayName("한개의 채널에서 모든 메세지를 조회합니다.")
  void success_findAllByChannelId() {
    //given
    messageRepository.saveAndFlush(new Message("안녕1", channelId, authorId));
    messageRepository.saveAndFlush(new Message("안녕2", channelId, authorId));
    messageRepository.saveAndFlush(new Message("안녕3", channelId, authorId));

    //when
    List<Message> result = messageRepository.findAllByChannelId(channelId);

    //then
    assertEquals(3, result.size());
  }

  @Test
  @DisplayName("한개의 채널에서 모든 메세지를 삭제합니다.")
  void success_deleteAllByChannelId() {
    //given
    messageRepository.saveAndFlush(new Message("안녕1", channelId, authorId));
    messageRepository.saveAndFlush(new Message("안녕2", channelId, authorId));
    messageRepository.saveAndFlush(new Message("안녕3", channelId, authorId));

    //when
    messageRepository.deleteAllByChannelId(channelId);

    //then
    List<Message> result = messageRepository.findAllByChannelId(channelId);
    assertEquals(0, result.size());
  }
}
