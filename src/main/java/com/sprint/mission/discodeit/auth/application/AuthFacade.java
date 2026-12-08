package com.sprint.mission.discodeit.auth.application;

import com.sprint.mission.discodeit.auth.application.service.AuthService;
import com.sprint.mission.discodeit.auth.domain.JwtInformation;
import com.sprint.mission.discodeit.auth.web.dto.UserRoleUpdateRequest;
import com.sprint.mission.discodeit.user.api.UserInfo;
import jakarta.servlet.http.Cookie;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthFacade {

  public static final String REFRESH_TOKEN_COOKIE_NAME = "REFRESH_TOKEN";

  private final AuthService authService;

  public UserInfo updateRole(UserRoleUpdateRequest request) {
    return authService.updateRole(request);
  }

  public JwtInformation refreshToken(String refreshToken) {
    return authService.refreshToken(refreshToken);
  }

  public Cookie createRefreshTokenCookie(String refreshToken) {
    return authService.createRefreshTokenCookie(refreshToken);
  }
}
