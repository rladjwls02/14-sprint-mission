package com.sprint.mission.discodeit.auth.infra;

import com.sprint.mission.discodeit.user.api.UserQueryApi;
import com.sprint.mission.discodeit.user.api.UserAuthInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DiscodeitUserDetailsService implements UserDetailsService {

  private final UserQueryApi userQueryApi;

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    UserAuthInfo retrieved = userQueryApi.findAuthByUsername(username)
        .orElseThrow(() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + username));
    return new DiscodeitUserDetails(retrieved.userDto(), retrieved.password());
  }
}
