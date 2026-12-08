package com.sprint.mission.discodeit.auth.api;

import java.util.UUID;

public interface UserSessionApi {

  boolean isOnline(UUID userId);

  void invalidate(UUID userId);
}
