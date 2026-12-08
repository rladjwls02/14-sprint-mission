package com.sprint.mission.discodeit.channel.application;

import com.sprint.mission.discodeit.channel.application.service.ChannelService;
import com.sprint.mission.discodeit.channel.web.dto.ChannelDto;
import com.sprint.mission.discodeit.channel.web.dto.PrivateChannelCreateRequest;
import com.sprint.mission.discodeit.channel.web.dto.PublicChannelCreateRequest;
import com.sprint.mission.discodeit.channel.web.dto.PublicChannelUpdateRequest;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ChannelFacade {

  private final ChannelService channelService;

  public ChannelDto create(PublicChannelCreateRequest request) {
    return channelService.create(request);
  }

  public ChannelDto create(PrivateChannelCreateRequest request) {
    return channelService.create(request);
  }

  public ChannelDto update(UUID channelId, PublicChannelUpdateRequest request) {
    return channelService.update(channelId, request);
  }

  public void delete(UUID channelId) {
    channelService.delete(channelId);
  }

  public List<ChannelDto> findAllByUserId(UUID userId) {
    return channelService.findAllByUserId(userId);
  }
}
