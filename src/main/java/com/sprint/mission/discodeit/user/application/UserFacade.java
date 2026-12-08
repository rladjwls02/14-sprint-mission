package com.sprint.mission.discodeit.user.application;

import com.sprint.mission.discodeit.binarycontent.api.BinaryContentCreateCommand;
import com.sprint.mission.discodeit.user.application.service.UserService;
import com.sprint.mission.discodeit.user.application.service.UserStatusService;
import com.sprint.mission.discodeit.user.web.dto.UserCreateRequest;
import com.sprint.mission.discodeit.user.web.dto.UserDto;
import com.sprint.mission.discodeit.user.web.dto.UserStatusDto;
import com.sprint.mission.discodeit.user.web.dto.UserStatusUpdateRequest;
import com.sprint.mission.discodeit.user.web.dto.UserUpdateRequest;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserFacade {

  private final UserService userService;
  private final UserStatusService userStatusService;

  public UserDto create(UserCreateRequest userCreateRequest,
      Optional<BinaryContentCreateCommand> optionalProfileCreateRequest) {
    return userService.create(userCreateRequest, optionalProfileCreateRequest);
  }

  public UserDto update(UUID userId, UserUpdateRequest userUpdateRequest,
      Optional<BinaryContentCreateCommand> optionalProfileCreateRequest) {
    return userService.update(userId, userUpdateRequest, optionalProfileCreateRequest);
  }

  public void delete(UUID userId) {
    userService.delete(userId);
  }

  public List<UserDto> findAll() {
    return userService.findAll();
  }

  public UserStatusDto updateUserStatusByUserId(UUID userId, UserStatusUpdateRequest request) {
    return userStatusService.updateByUserId(userId, request);
  }
}
