package com.sprint.mission.discodeit.user.application.service;

import com.sprint.mission.discodeit.binarycontent.api.BinaryContentCreateCommand;
import com.sprint.mission.discodeit.user.api.UserCommandApi;
import com.sprint.mission.discodeit.user.api.UserQueryApi;
import com.sprint.mission.discodeit.user.web.dto.UserCreateRequest;
import com.sprint.mission.discodeit.user.web.dto.UserDto;
import com.sprint.mission.discodeit.user.web.dto.UserUpdateRequest;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserService extends UserQueryApi, UserCommandApi {

  UserDto create(UserCreateRequest userCreateRequest,
      Optional<BinaryContentCreateCommand> optionalProfileCreateCommand);

  UserDto find(UUID userId);

  List<UserDto> findAll();

  UserDto update(UUID userId, UserUpdateRequest userUpdateRequest,
      Optional<BinaryContentCreateCommand> optionalProfileCreateCommand);

  void delete(UUID userId);
}
