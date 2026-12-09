package com.sprint.mission.discodeit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;

import com.sprint.mission.discodeit.binarycontent.api.BinaryContentCommandApi;
import com.sprint.mission.discodeit.binarycontent.api.BinaryContentQueryApi;
import com.sprint.mission.discodeit.channel.api.ChannelQueryApi;
import com.sprint.mission.discodeit.channel.domain.exception.ChannelNotFoundException;
import com.sprint.mission.discodeit.message.web.dto.MessageCreateRequest;
import com.sprint.mission.discodeit.message.web.dto.MessageDto;
import com.sprint.mission.discodeit.message.web.dto.MessageUpdateRequest;
import com.sprint.mission.discodeit.message.domain.exception.MessageNotFoundException;
import com.sprint.mission.discodeit.message.application.service.BasicMessageService;
import com.sprint.mission.discodeit.message.application.mapper.MessageMapper;
import com.sprint.mission.discodeit.message.domain.Message;
import com.sprint.mission.discodeit.message.domain.MessageAttachmentsRepository;
import com.sprint.mission.discodeit.message.domain.MessageRepository;
import com.sprint.mission.discodeit.user.api.UserInfo;
import com.sprint.mission.discodeit.user.api.UserQueryApi;
import com.sprint.mission.discodeit.user.domain.Role;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
public class MessageUnitTest {
  @Mock
  private MessageRepository messageRepository;
  @Mock
  private MessageAttachmentsRepository messageAttachmentsRepository;
  @Mock
  private ChannelQueryApi channelQueryApi;
  @Mock
  private UserQueryApi userQueryApi;
  @Mock
  private BinaryContentQueryApi binaryContentQueryApi;
  @Mock
  private BinaryContentCommandApi binaryContentCommandApi;
  @Mock
  private ApplicationEventPublisher eventPublisher;

  private BasicMessageService messageService;

  @BeforeEach
  void setUp() {
    this.messageService = new BasicMessageService(
        messageRepository,
        messageAttachmentsRepository,
        channelQueryApi,
        userQueryApi,
        binaryContentQueryApi,
        binaryContentCommandApi,
        new MessageMapper(),
        eventPublisher
    );
  }

  @Test
  @DisplayName("정상적인 입력을 받은 메세지는 생성이 된다")
  void success_newMessage_CorrectRequest() {
    //given
    UUID channelId = UUID.randomUUID();
    UUID authorId = UUID.randomUUID();
    UserInfo authorDto = new UserInfo(
        authorId, Instant.now(), null, "kimoo", "kim@gmail.com", null, false, null, Role.USER
    );
    MessageCreateRequest request = new MessageCreateRequest(
        "테스트 메세지입니다.",
        channelId,
        authorId
    );

    given(userQueryApi.findInfo(authorId))
        .willReturn(Optional.of(authorDto));
    given(messageRepository.save(any(Message.class)))
        .willAnswer(returnsFirstArg());

    //when
    MessageDto messageDto = messageService.create(request, List.of());

    //then
    assertEquals("테스트 메세지입니다.", messageDto.content());
    assertEquals(channelId, messageDto.channelId());
    assertEquals(authorId, messageDto.authorId());
  }

  @Test
  @DisplayName("존재하지 않는 채널에 메세지를 생성하면 예외를 반환한다")
  void fail_newMessage_NotFoundChannel() {
    //given
    UUID channelId = UUID.randomUUID();
    MessageCreateRequest request = new MessageCreateRequest(
        "테스트 메세지입니다.",
        channelId,
        UUID.randomUUID()
    );

    willThrow(new ChannelNotFoundException(channelId))
        .given(channelQueryApi)
        .validateExists(channelId);

    //when,then
    assertThrows(
        ChannelNotFoundException.class,
        () -> messageService.create(request, List.of())
    );
  }

  @Test
  @DisplayName("정상적인 업데이트요청을 받은 메세지는 업데이트가 된다")
  void success_updateMessage_CorrectRequest() {
    //given
    UUID channelId = UUID.randomUUID();
    UUID authorId = UUID.randomUUID();
    Message message = new Message("수정 전 메세지입니다.", channelId, authorId);
    MessageUpdateRequest request = new MessageUpdateRequest("수정 된 메세지입니다.");

    given(messageRepository.findById(message.getId()))
        .willReturn(Optional.of(message));
    given(messageAttachmentsRepository.findAllByMessageId(message.getId()))
        .willReturn(List.of());
    given(userQueryApi.findInfo(authorId))
        .willReturn(Optional.empty());

    //when
    MessageDto messageDto = messageService.update(message.getId(), request);

    //then
    assertEquals("수정 된 메세지입니다.", messageDto.content());
  }

  @Test
  @DisplayName("존재하지 않는 메세지아이디로 업데이트요청을 받으면 예외를 반환한다")
  void fail_updateMessage_NotFoundMessage() {
    //given
    UUID messageId = UUID.randomUUID();
    MessageUpdateRequest request = new MessageUpdateRequest("수정 된 메세지입니다.");

    given(messageRepository.findById(messageId))
        .willReturn(Optional.empty());

    //when,then
    assertThrows(
        MessageNotFoundException.class,
        () -> messageService.update(messageId, request)
    );
  }

  @Test
  @DisplayName("정상적인 메세지삭제 요청을 받으면 메세지를 삭제한다")
  void success_deleteMessage_CorrectRequest() {
    //given
    UUID channelId = UUID.randomUUID();
    UUID authorId = UUID.randomUUID();
    Message message = new Message("테스트 메세지입니다.", channelId, authorId);

    given(messageRepository.findById(message.getId()))
        .willReturn(Optional.of(message));
    given(messageAttachmentsRepository.findAllByMessageId(message.getId()))
        .willReturn(List.of());

    //when
    messageService.delete(message.getId());

    //then
    then(messageRepository).should().delete(message);
  }

  @Test
  @DisplayName("존재하지않는 메세지삭제 요청을 받으면 예외를 반환한다")
  void fail_deleteMessage_NotFoundMessage() {
    //given
    UUID messageId = UUID.randomUUID();

    given(messageRepository.findById(messageId))
        .willReturn(Optional.empty());

    //when,then
    assertThrows(
        MessageNotFoundException.class,
        () -> messageService.delete(messageId)
    );
  }
}
