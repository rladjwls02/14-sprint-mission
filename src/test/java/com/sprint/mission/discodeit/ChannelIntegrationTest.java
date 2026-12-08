package com.sprint.mission.discodeit;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sprint.mission.discodeit.auth.domain.JwtInformation;
import com.sprint.mission.discodeit.auth.domain.JwtRegistry;
import com.sprint.mission.discodeit.auth.infra.DiscodeitUserDetails;
import com.sprint.mission.discodeit.auth.infra.JwtTokenProvider;
import com.sprint.mission.discodeit.channel.domain.ChannelType;
import com.sprint.mission.discodeit.channel.web.dto.PublicChannelCreateRequest;
import com.sprint.mission.discodeit.channel.domain.Channel;
import com.sprint.mission.discodeit.channel.domain.ChannelRepository;
import com.sprint.mission.discodeit.user.domain.Role;
import com.sprint.mission.discodeit.user.application.mapper.UserMapper;
import com.sprint.mission.discodeit.user.domain.User;
import com.sprint.mission.discodeit.user.domain.UserRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class ChannelIntegrationTest {

  private static final String CSRF_TOKEN = "test-csrf-token";

  @Autowired
  private MockMvc mockMvc;
  @Autowired
  private ObjectMapper objectMapper;
  @Autowired
  private ChannelRepository channelRepository;
  @Autowired
  private UserRepository userRepository;
  @Autowired
  private UserMapper userMapper;
  @Autowired
  private JwtTokenProvider jwtTokenProvider;
  @Autowired
  private JwtRegistry jwtRegistry;

  private User manager;
  private String accessToken;

  @BeforeEach
  void setUp() throws Exception {
    User user = new User("channelManager", "manager@gmail.com", "1234", null);
    user.updateRole(Role.CHANNEL_MANAGER);
    manager = userRepository.saveAndFlush(user);

    DiscodeitUserDetails userDetails = new DiscodeitUserDetails(
        userMapper.toInfo(manager), manager.getPassword()
    );
    accessToken = jwtTokenProvider.generateAccessToken(userDetails);
    String refreshToken = jwtTokenProvider.generateRefreshToken(userDetails);
    jwtRegistry.registerJwtInformation(
        new JwtInformation(userDetails.getUserDto(), accessToken, refreshToken)
    );
  }

  @AfterEach
  void tearDown() {
    jwtRegistry.invalidateJwtInformationByUserId(manager.getId());
  }

  @Test
  @DisplayName("채널생성 API를 호출하고 채널을 생성한다")
  void success_newChannel() throws Exception {
    PublicChannelCreateRequest request = new PublicChannelCreateRequest(
        "테스트 채널",
        "테스트 채널입니다"
    );

    mockMvc.perform(
            post("/api/channels/public")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .cookie(new Cookie("XSRF-TOKEN", CSRF_TOKEN))
                .header("X-XSRF-TOKEN", CSRF_TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.name").value("테스트 채널"));

    assertTrue(channelRepository.count() == 1);
  }

  @Test
  @DisplayName("채널삭제 API를 호출하고 채널을 삭제를한다")
  void success_deleteChannel() throws Exception {
    Channel channel = channelRepository.saveAndFlush(
        new Channel(
            ChannelType.PUBLIC,
            "테스트 채널",
            "테스트 채널입니다"
        )
    );

    mockMvc.perform(
            delete("/api/channels/{channelId}", channel.getId())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .cookie(new Cookie("XSRF-TOKEN", CSRF_TOKEN))
                .header("X-XSRF-TOKEN", CSRF_TOKEN)
        )
        .andExpect(status().isNoContent());

    assertTrue(channelRepository.findById(channel.getId()).isEmpty());
  }
}
