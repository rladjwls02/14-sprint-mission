package com.sprint.mission.discodeit.user.api;

import com.sprint.mission.discodeit.user.domain.Role;
import java.util.UUID;

public interface UserCommandApi {

  UserInfo updateRole(UUID userId, Role newRole);

  void initAdmin(String username, String email, String rawPassword);
}
