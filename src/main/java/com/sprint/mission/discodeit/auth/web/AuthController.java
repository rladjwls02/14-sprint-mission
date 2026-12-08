package com.sprint.mission.discodeit.auth.web;

import com.sprint.mission.discodeit.auth.application.AuthFacade;
import com.sprint.mission.discodeit.auth.domain.JwtInformation;
import com.sprint.mission.discodeit.auth.web.dto.JwtDto;
import com.sprint.mission.discodeit.auth.web.dto.UserRoleUpdateRequest;
import com.sprint.mission.discodeit.user.api.UserInfo;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/auth")
public class AuthController implements AuthApiDocs {

  private final AuthFacade authFacade;

  @GetMapping("csrf-token")
  public ResponseEntity<Void> getCsrfToken(CsrfToken csrfToken) {
    csrfToken.getToken();
    log.debug("CSRF 토큰 발급 요청");
    return ResponseEntity
        .status(HttpStatus.NO_CONTENT)
        .build();
  }

  @PutMapping("role")
  public ResponseEntity<UserInfo> updateRole(@Valid @RequestBody UserRoleUpdateRequest request) {
    UserInfo target = authFacade.updateRole(request);
    log.debug("사용자 권한 업데이트: {}", request.newRole());
    return ResponseEntity
        .status(HttpStatus.OK)
        .body(target);
  }

  @PostMapping("refresh")
  public ResponseEntity<JwtDto> refresh(
      @CookieValue(value = AuthFacade.REFRESH_TOKEN_COOKIE_NAME, required = false) String refreshToken,
      HttpServletResponse response
  ) {
    JwtInformation jwtInformation = authFacade.refreshToken(refreshToken);
    Cookie refreshCookie = authFacade.createRefreshTokenCookie(jwtInformation.getRefreshToken());
    response.addCookie(refreshCookie);

    JwtDto body = new JwtDto(jwtInformation.getUserDto(), jwtInformation.getAccessToken());
    return ResponseEntity
        .status(HttpStatus.OK)
        .body(body);
  }
}
