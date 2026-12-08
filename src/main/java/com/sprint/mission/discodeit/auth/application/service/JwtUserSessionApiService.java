package com.sprint.mission.discodeit.auth.application.service;

import com.sprint.mission.discodeit.auth.api.UserSessionApi;
import com.sprint.mission.discodeit.auth.domain.JwtRegistry;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JwtUserSessionApiService implements UserSessionApi {

  private final JwtRegistry jwtRegistry;

  @Override
  public boolean isOnline(UUID userId) {
    return jwtRegistry.hasActiveJwtInformationByUserId(userId);
  }

  @Override
  public void invalidate(UUID userId) {
    jwtRegistry.invalidateJwtInformationByUserId(userId);
  }
}
