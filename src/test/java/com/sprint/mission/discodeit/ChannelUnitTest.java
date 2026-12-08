package com.sprint.mission.discodeit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import com.sprint.mission.discodeit.channel.web.dto.ChannelDto;
import com.sprint.mission.discodeit.channel.domain.ChannelType;
import com.sprint.mission.discodeit.channel.web.dto.PublicChannelCreateRequest;
import com.sprint.mission.discodeit.channel.web.dto.PublicChannelUpdateRequest;
import com.sprint.mission.discodeit.channel.domain.exception.ChannelNotFoundException;
import com.sprint.mission.discodeit.channel.application.service.BasicChannelService;
import com.sprint.mission.discodeit.channel.application.mapper.ChannelMapper;
import com.sprint.mission.discodeit.channel.domain.Channel;
import com.sprint.mission.discodeit.channel.domain.ChannelRepository;
import com.sprint.mission.discodeit.channel.domain.ReadStatusRepository;
import com.sprint.mission.discodeit.message.api.MessageCommandApi;
import com.sprint.mission.discodeit.message.api.MessageQueryApi;
import com.sprint.mission.discodeit.user.api.UserQueryApi;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class ChannelUnitTest {
  @Mock
  private ChannelRepository channelRepository;
  @Mock
  private ReadStatusRepository readStatusRepository;
  @Mock
  private UserQueryApi userQueryApi;
  @Mock
  private MessageQueryApi messageQueryApi;
  @Mock
  private MessageCommandApi messageCommandApi;

  private BasicChannelService channelService;

  @BeforeEach
  void setUp() {
    this.channelService = new BasicChannelService(
        channelRepository,
        readStatusRepository,
        userQueryApi,
        messageQueryApi,
        messageCommandApi,
        new ChannelMapper()
    );
  }

  @Test
  @DisplayName("정상적인 입력을 받은 채널은 생성이 된다")
  void success_newChannel_CorrectRequest() {
    //given
    PublicChannelCreateRequest request = new PublicChannelCreateRequest(
        "테스트채널",
        "테스트 채널 생성입니다."
    );
    given(channelRepository.save(any(Channel.class)))
        .willAnswer(returnsFirstArg());
    given(messageQueryApi.findLastMessageAt(any(UUID.class)))
        .willReturn(Instant.MIN);

    //when
    ChannelDto channelDto = channelService.create(request);

    //then
    assertEquals("테스트채널", channelDto.name());
    assertEquals(ChannelType.PUBLIC, channelDto.type());
  }

  @Test
  @DisplayName("정상적인 업데이트요청을 받은 채널은 업데이트가 된다")
  void success_updateChannel_CorrectRequest() {
    //given
    UUID uuid = UUID.randomUUID();
    Channel channel = new Channel(
        ChannelType.PUBLIC,
        "테스트채널",
        "테스트 채널 생성입니다."
    );

    PublicChannelUpdateRequest request = new PublicChannelUpdateRequest(
        "업데이트 된 테스트채널",
        "테스트 채널을 업데이트 했습니다."
    );
    given(channelRepository.findById(uuid))
        .willReturn(Optional.of(channel));
    given(messageQueryApi.findLastMessageAt(channel.getId()))
        .willReturn(Instant.MIN);

    //when
    ChannelDto newChannelDto = channelService.update(uuid, request);

    //then
    assertEquals("업데이트 된 테스트채널", newChannelDto.name());
  }

  @Test
  @DisplayName("존재하지 않는 채널아이디로 업데이트요청을 받으면 예외를 반환한다.")
  void fail_updateChannel_NotFoundChannel() {
    //given
    UUID uuid = UUID.randomUUID();

    PublicChannelUpdateRequest request = new PublicChannelUpdateRequest(
        "업데이트 된 테스트채널",
        "테스트 채널을 업데이트 했습니다."
    );

    given(channelRepository.findById(uuid))
        .willReturn(Optional.empty());

    //when,then
    assertThrows(
        ChannelNotFoundException.class,
        () -> channelService.update(uuid, request));
  }

  @Test
  @DisplayName("정상적인 채널삭제 요청을 받으면 채널을 삭제한다.")
  void success_deleteChannel_CorrectRequest() {
    //given
    Channel channel = new Channel(
        ChannelType.PUBLIC,
        "테스트채널",
        "테스트 채널 생성입니다."
    );

    given(channelRepository.findById(channel.getId()))
        .willReturn(Optional.of(channel));

    //when
    channelService.delete(channel.getId());

    //then
    verify(messageCommandApi).deleteAllByChannelId(channel.getId());
    verify(readStatusRepository).deleteAllByChannelId(channel.getId());
    verify(channelRepository).deleteById(channel.getId());
  }

  @Test
  @DisplayName("존재하지않는 채널삭제 요청을 받으면 예외를 반환한다.")
  void fail_deleteChannel_NotFoundChannel() {
    //given
    UUID uuid = UUID.randomUUID();

    given(channelRepository.findById(uuid))
        .willReturn(Optional.empty());

    //when,then
    assertThrows(ChannelNotFoundException.class,
        () -> channelService.delete(uuid));
  }
}
