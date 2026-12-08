package com.sprint.mission.discodeit.channel.application.service;

import com.sprint.mission.discodeit.channel.api.ChannelQueryApi;
import com.sprint.mission.discodeit.channel.web.dto.ChannelDto;
import com.sprint.mission.discodeit.channel.web.dto.PrivateChannelCreateRequest;
import com.sprint.mission.discodeit.channel.web.dto.PublicChannelCreateRequest;
import com.sprint.mission.discodeit.channel.web.dto.PublicChannelUpdateRequest;
import java.util.List;
import java.util.UUID;

public interface ChannelService extends ChannelQueryApi {

  ChannelDto create(PublicChannelCreateRequest request);

  ChannelDto create(PrivateChannelCreateRequest request);

  ChannelDto find(UUID channelId);

  List<ChannelDto> findAllByUserId(UUID userId);

  ChannelDto update(UUID channelId, PublicChannelUpdateRequest request);

  void delete(UUID channelId);
}
