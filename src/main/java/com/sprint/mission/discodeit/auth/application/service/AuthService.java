package com.sprint.mission.discodeit.auth.application.service;

import com.sprint.mission.discodeit.auth.domain.JwtInformation;
import com.sprint.mission.discodeit.auth.web.dto.UserRoleUpdateRequest;
import com.sprint.mission.discodeit.user.api.UserInfo;
import jakarta.servlet.http.Cookie;

public interface AuthService {

  UserInfo updateRole(UserRoleUpdateRequest request);

  JwtInformation refreshToken(String refreshToken);

  Cookie createRefreshTokenCookie(String refreshToken);
}
