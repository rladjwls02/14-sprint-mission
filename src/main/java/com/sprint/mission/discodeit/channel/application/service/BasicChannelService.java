package com.sprint.mission.discodeit.channel.application.service;

import com.sprint.mission.discodeit.channel.api.ChannelInfo;
import com.sprint.mission.discodeit.channel.application.mapper.ChannelMapper;
import com.sprint.mission.discodeit.channel.web.dto.ChannelDto;
import com.sprint.mission.discodeit.channel.domain.ChannelType;
import com.sprint.mission.discodeit.channel.web.dto.PrivateChannelCreateRequest;
import com.sprint.mission.discodeit.channel.web.dto.PublicChannelCreateRequest;
import com.sprint.mission.discodeit.channel.web.dto.PublicChannelUpdateRequest;
import com.sprint.mission.discodeit.channel.domain.exception.ChannelNotFoundException;
import com.sprint.mission.discodeit.channel.domain.exception.PrivateChannelUpdateException;
import com.sprint.mission.discodeit.channel.domain.Channel;
import com.sprint.mission.discodeit.channel.domain.ReadStatus;
import com.sprint.mission.discodeit.channel.domain.ChannelRepository;
import com.sprint.mission.discodeit.channel.domain.ReadStatusRepository;
import com.sprint.mission.discodeit.message.api.MessageCommandApi;
import com.sprint.mission.discodeit.message.api.MessageQueryApi;
import com.sprint.mission.discodeit.user.api.UserQueryApi;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
@Slf4j
public class BasicChannelService implements ChannelService {

  private final ChannelRepository channelRepository;
  private final ReadStatusRepository readStatusRepository;
  private final UserQueryApi userQueryApi;
  private final MessageQueryApi messageQueryApi;
  private final MessageCommandApi messageCommandApi;
  private final ChannelMapper channelMapper;

  @Override
  @PreAuthorize("hasRole('CHANNEL_MANAGER')")
  public ChannelDto create(PublicChannelCreateRequest request) {
    log.info("공개 채널 생성 요청 - 입력 채널명: {}", request.name());
    String name = request.name();
    String description = request.description();
    Channel channel = new Channel(ChannelType.PUBLIC, name, description);

    Channel newChannel = channelRepository.save(channel);
    return toDto(newChannel);
  }

  @Override
  @Transactional
  public ChannelDto create(PrivateChannelCreateRequest request) {
    log.info("비공개 채널 생성 시작 - 채널타입: {}", ChannelType.PRIVATE);
    Channel channel = new Channel(ChannelType.PRIVATE, null, null);
    Channel createdChannel = channelRepository.save(channel);

    request.participantIds().forEach(userId -> {
      userQueryApi.validateExists(userId);
      readStatusRepository.save(
          new ReadStatus(userId, createdChannel.getId(), channel.getCreatedAt(), true)
      );
    });

    return toDto(createdChannel);
  }

  @Override
  public boolean existsById(UUID channelId) {
    return channelRepository.existsById(channelId);
  }

  @Override
  public void validateExists(UUID channelId) {
    if (!channelRepository.existsById(channelId)) {
      throw new ChannelNotFoundException(channelId);
    }
  }

  @Override
  public ChannelDto find(UUID channelId) {
    return channelRepository.findById(channelId)
        .map(this::toDto)
        .orElseThrow(() -> new ChannelNotFoundException(channelId));
  }

  @Override
  @PreAuthorize("#userId == principal.userDto.id()")
  public List<ChannelDto> findAllByUserId(UUID userId) {
    List<UUID> mySubscribedChannelIds = readStatusRepository.findAllByUserId(userId).stream()
        .map(ReadStatus::getChannelId)
        .toList();

    return channelRepository.findAll().stream()
        .filter(channel ->
            channel.getType().equals(ChannelType.PUBLIC)
                || mySubscribedChannelIds.contains(channel.getId())
        )
        .map(this::toDto)
        .toList();
  }

  @Override
  @Transactional
  @PreAuthorize("hasRole('CHANNEL_MANAGER')")
  public ChannelDto update(UUID channelId, PublicChannelUpdateRequest request) {
    log.info("채널 업데이트 요청 - 채널아이디: {}", channelId);
    String newName = request.newName();
    String newDescription = request.newDescription();
    Channel channel = channelRepository.findById(channelId)
        .orElseThrow(() -> new ChannelNotFoundException(channelId));
    if (channel.getType().equals(ChannelType.PRIVATE)) {
      throw new PrivateChannelUpdateException(channelId);
    }
    channel.update(newName, newDescription);
    return toDto(channel);
  }

  @Override
  @Transactional
  @PreAuthorize("hasRole('CHANNEL_MANAGER')")
  public void delete(UUID channelId) {
    log.info("채널 삭제 요청 - 채널아이디: {}", channelId);
    Channel channel = channelRepository.findById(channelId)
        .orElseThrow(() -> new ChannelNotFoundException(channelId));

    messageCommandApi.deleteAllByChannelId(channel.getId());
    readStatusRepository.deleteAllByChannelId(channel.getId());
    channelRepository.deleteById(channelId);
  }

  private ChannelDto toDto(Channel channel) {
    Instant lastMessageAt = messageQueryApi.findLastMessageAt(channel.getId());

    List<UUID> participantIds = new ArrayList<>();
    if (channel.getType().equals(ChannelType.PRIVATE)) {
      readStatusRepository.findAllByChannelId(channel.getId())
          .stream()
          .map(ReadStatus::getUserId)
          .forEach(participantIds::add);
    }

    return channelMapper.toDto(channel, participantIds, lastMessageAt);
  }

  @Override
  public Optional<ChannelInfo> findInfo(UUID channelId) {
    return channelRepository.findById(channelId)
        .map(channel -> new ChannelInfo(channel.getId(), channel.getType(), channel.getName()));
  }
}
