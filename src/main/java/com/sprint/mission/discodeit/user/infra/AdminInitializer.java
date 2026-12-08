package com.sprint.mission.discodeit.user.infra;

import com.sprint.mission.discodeit.user.api.UserCommandApi;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminInitializer implements ApplicationRunner {

  private final UserCommandApi userCommandApi;

  @Value("${discodeit.admin.username}")
  private String username;

  @Value("${discodeit.admin.email}")
  private String email;

  @Value("${discodeit.admin.password}")
  private String password;

  @Override
  public void run(ApplicationArguments args) {
    userCommandApi.initAdmin(username, email, password);
  }
}
