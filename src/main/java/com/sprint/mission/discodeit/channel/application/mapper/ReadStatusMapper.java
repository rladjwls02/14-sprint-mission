package com.sprint.mission.discodeit.channel.application.mapper;

import com.sprint.mission.discodeit.channel.web.dto.ReadStatusDto;
import com.sprint.mission.discodeit.channel.domain.ReadStatus;
import org.springframework.stereotype.Component;

@Component
public class ReadStatusMapper {

  public ReadStatusDto toDto(ReadStatus readStatus) {
    return new ReadStatusDto(
        readStatus.getId(),
        readStatus.getCreatedAt(),
        readStatus.getUpdatedAt(),
        readStatus.getUserId(),
        readStatus.getChannelId(),
        readStatus.getLastReadAt(),
        readStatus.isNotificationEnabled()
    );
  }
}
