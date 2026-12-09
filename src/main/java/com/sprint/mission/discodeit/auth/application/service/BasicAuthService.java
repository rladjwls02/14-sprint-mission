package com.sprint.mission.discodeit.auth.application.service;

import com.nimbusds.jose.JOSEException;
import com.sprint.mission.discodeit.auth.api.event.RoleUpdatedEvent;
import com.sprint.mission.discodeit.auth.domain.AuthErrorCode;
import com.sprint.mission.discodeit.auth.domain.JwtInformation;
import com.sprint.mission.discodeit.auth.domain.JwtRegistry;
import com.sprint.mission.discodeit.auth.domain.exception.AuthException;
import com.sprint.mission.discodeit.auth.infra.DiscodeitUserDetails;
import com.sprint.mission.discodeit.auth.infra.JwtTokenProvider;
import com.sprint.mission.discodeit.auth.web.dto.UserRoleUpdateRequest;
import com.sprint.mission.discodeit.user.api.UserCommandApi;
import com.sprint.mission.discodeit.user.api.UserInfo;
import com.sprint.mission.discodeit.user.api.UserQueryApi;
import com.sprint.mission.discodeit.user.domain.Role;
import jakarta.servlet.http.Cookie;
import java.util.Date;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class BasicAuthService implements AuthService {

  private final UserCommandApi userCommandApi;
  private final JwtTokenProvider jwtTokenProvider;
  private final UserDetailsService userDetailsService;
  private final JwtRegistry jwtRegistry;
  private final UserQueryApi userQueryApi;
  private final ApplicationEventPublisher eventPublisher;

  @Override
  @Transactional
  @PreAuthorize("hasRole('ADMIN')")
  public UserInfo updateRole(UserRoleUpdateRequest request) {
    Role oldRole = userQueryApi.findInfo(request.userId())
        .map(UserInfo::role)
        .orElse(null);

    UserInfo updatedUser = userCommandApi.updateRole(request.userId(), request.newRole());
    /* 권한 변경된 사용자가 로그인 상태라면 강제 로그아웃 */
    jwtRegistry.invalidateJwtInformationByUserId(updatedUser.id());
    /* 이전권한이 널이아니고, 새로운 권한이 들어와따면 변경하고 이벤트 발행 */
    if (oldRole != null && oldRole != request.newRole()) {
      eventPublisher.publishEvent(
          new RoleUpdatedEvent(updatedUser.id(), oldRole, request.newRole())
      );
    }
    return updatedUser;
  }

  @Override
  public JwtInformation refreshToken(String refreshToken) {
    /* 토큰이 비어있거나, 서명/만료 검증 실패 또는 레지스트리에 존재하지 않는 토큰인 경우 */
    if (refreshToken == null
        || !jwtTokenProvider.validateRefreshToken(refreshToken)
        || !jwtRegistry.hasActiveJwtInformationByRefreshToken(refreshToken)) {
      throw new AuthException(AuthErrorCode.INVALID_TOKEN, Map.of());
    }
    /* 토큰에서 유저 식별값 가져오기 */
    String username = jwtTokenProvider.getUsernameFromToken(refreshToken);
    DiscodeitUserDetails userDetails = (DiscodeitUserDetails) userDetailsService.loadUserByUsername(
        username);

    /* 액세스 토큰, 리프레시 토큰 함께 재발급
     * 근데 rotation방식을 사용하면 리프레시 토큰도 유효기간이 계속 초기화됌
     * 처음 설정한 리프레시토큰 유효기간이 의미가 없게되버림,
     * 그래서 리프레시 토큰 발급시간이랑 만료시간을 추출,
     * 재발급시 위에서 추출한 리프레시 토큰 발행시각, 만료시간 사용해서 토큰유효기간 고정 */
    Date originalIssueTime = jwtTokenProvider.getIssueTimeFromToken(refreshToken);
    Date originalExpirationTime = jwtTokenProvider.getExpirationTimeFromToken(refreshToken);
    try {
      String newAccessToken = jwtTokenProvider.generateAccessToken(userDetails);
      String newRefreshToken = jwtTokenProvider.generateRefreshToken(
          userDetails, originalIssueTime, originalExpirationTime);
      JwtInformation newJwtInformation = new JwtInformation(
          userDetails.getUserDto(), newAccessToken, newRefreshToken);
      jwtRegistry.rotateJwtInformation(refreshToken, newJwtInformation);
      return newJwtInformation;
    } catch (JOSEException e) {
      throw new AuthException(AuthErrorCode.INVALID_TOKEN, Map.of());
    }
  }

  @Override
  public Cookie createRefreshTokenCookie(String refreshToken) {
    return jwtTokenProvider.generateRefreshTokenCookie(refreshToken);
  }
}
