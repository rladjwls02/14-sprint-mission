package com.sprint.mission.discodeit.channel.application;

import com.sprint.mission.discodeit.channel.application.service.ReadStatusService;
import com.sprint.mission.discodeit.channel.web.dto.ReadStatusCreateRequest;
import com.sprint.mission.discodeit.channel.web.dto.ReadStatusDto;
import com.sprint.mission.discodeit.channel.web.dto.ReadStatusUpdateRequest;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReadStatusFacade {

  private final ReadStatusService readStatusService;

  public ReadStatusDto create(ReadStatusCreateRequest request) {
    return readStatusService.create(request);
  }

  public ReadStatusDto update(UUID readStatusId, ReadStatusUpdateRequest request) {
    return readStatusService.update(readStatusId, request);
  }

  public List<ReadStatusDto> findAllByUserId(UUID userId) {
    return readStatusService.findAllByUserId(userId);
  }
}
