package com.sprint.mission.discodeit.user.api;

import java.util.Optional;
import java.util.UUID;

public interface UserQueryApi {

  boolean existsById(UUID userId);

  void validateExists(UUID userId);

  Optional<UserInfo> findInfo(UUID userId);

  Optional<UserAuthInfo> findAuthByUsername(String username);
}
