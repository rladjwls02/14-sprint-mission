package com.sprint.mission.discodeit.user.application.service;

import com.sprint.mission.discodeit.user.web.dto.UserStatusCreateRequest;
import com.sprint.mission.discodeit.user.web.dto.UserStatusDto;
import com.sprint.mission.discodeit.user.web.dto.UserStatusUpdateRequest;
import java.util.List;
import java.util.UUID;

public interface UserStatusService {

  UserStatusDto create(UserStatusCreateRequest request);

  UserStatusDto find(UUID userStatusId);

  List<UserStatusDto> findAll();

  UserStatusDto update(UUID userStatusId, UserStatusUpdateRequest request);

  UserStatusDto updateByUserId(UUID userId, UserStatusUpdateRequest request);

  void delete(UUID userStatusId);
}
