package com.sprint.mission.discodeit.channel.application.service;

import com.sprint.mission.discodeit.channel.application.mapper.ReadStatusMapper;
import com.sprint.mission.discodeit.channel.web.dto.ReadStatusCreateRequest;
import com.sprint.mission.discodeit.channel.web.dto.ReadStatusDto;
import com.sprint.mission.discodeit.channel.web.dto.ReadStatusUpdateRequest;
import com.sprint.mission.discodeit.channel.domain.exception.ChannelNotFoundException;
import com.sprint.mission.discodeit.channel.domain.exception.ReadStatusNotFoundException;
import com.sprint.mission.discodeit.channel.domain.Channel;
import com.sprint.mission.discodeit.channel.domain.ChannelRepository;
import com.sprint.mission.discodeit.channel.domain.ChannelType;
import com.sprint.mission.discodeit.channel.domain.ReadStatus;
import com.sprint.mission.discodeit.channel.domain.ReadStatusRepository;
import com.sprint.mission.discodeit.user.api.UserQueryApi;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class BasicReadStatusService implements ReadStatusService {

  private final ReadStatusRepository readStatusRepository;
  private final ChannelRepository channelRepository;
  private final UserQueryApi userQueryApi;
  private final ReadStatusMapper readStatusMapper;

  @Override
  public ReadStatusDto create(ReadStatusCreateRequest request) {
    UUID userId = request.userId();
    UUID channelId = request.channelId();

    userQueryApi.validateExists(userId);
    Channel channel = channelRepository.findById(channelId)
        .orElseThrow(() -> new ChannelNotFoundException(channelId));

    return readStatusMapper.toDto(readStatusRepository.findAllByUserId(userId).stream()
        .filter(readStatus -> readStatus.getChannelId().equals(channelId))
        .findFirst()
        .orElseGet(
            () -> {
              Instant lastReadAt = request.lastReadAt();
              boolean notificationEnabled = channel.getType() == ChannelType.PRIVATE;
              ReadStatus readStatus = new ReadStatus(userId, channelId, lastReadAt,
                  notificationEnabled);
              return readStatusRepository.save(readStatus);
            }
        ));
  }

  @Override
  public ReadStatusDto find(UUID readStatusId) {
    return readStatusRepository.findById(readStatusId)
        .map(readStatusMapper::toDto)
        .orElseThrow(() -> new ReadStatusNotFoundException(readStatusId));
  }

  @Override
  @PreAuthorize("#userId == principal.userDto.id()")
  public List<ReadStatusDto> findAllByUserId(UUID userId) {
    return readStatusRepository.findAllByUserId(userId).stream()
        .map(readStatusMapper::toDto)
        .toList();
  }

  @Override
  @Transactional
  public ReadStatusDto update(UUID readStatusId, ReadStatusUpdateRequest request) {
    Instant newLastReadAt = request.newLastReadAt();
    Boolean newNotificationEnabled = request.newNotificationEnabled();
    ReadStatus readStatus = readStatusRepository.findById(readStatusId)
        .orElseThrow(() -> new ReadStatusNotFoundException(readStatusId));
    readStatus.update(newLastReadAt, newNotificationEnabled);
    return readStatusMapper.toDto(readStatus);
  }

  @Override
  public void delete(UUID readStatusId) {
    if (!readStatusRepository.existsById(readStatusId)) {
      throw new ReadStatusNotFoundException(readStatusId);
    }
    readStatusRepository.deleteById(readStatusId);
  }

  @Override
  @Transactional(readOnly = true)
  public List<UUID> findNotifyUserIds(UUID channelId) {
    return readStatusRepository.findNotifyUserIds(channelId);
  }
}
