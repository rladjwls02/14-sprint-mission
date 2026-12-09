package com.sprint.mission.discodeit.channel.application.service;

import com.sprint.mission.discodeit.channel.api.ReadStatusQueryApi;
import com.sprint.mission.discodeit.channel.web.dto.ReadStatusCreateRequest;
import com.sprint.mission.discodeit.channel.web.dto.ReadStatusDto;
import com.sprint.mission.discodeit.channel.web.dto.ReadStatusUpdateRequest;
import java.util.List;
import java.util.UUID;

public interface ReadStatusService extends ReadStatusQueryApi {

  ReadStatusDto create(ReadStatusCreateRequest request);

  ReadStatusDto find(UUID readStatusId);

  List<ReadStatusDto> findAllByUserId(UUID userId);

  ReadStatusDto update(UUID readStatusId, ReadStatusUpdateRequest request);

  void delete(UUID readStatusId);
}
