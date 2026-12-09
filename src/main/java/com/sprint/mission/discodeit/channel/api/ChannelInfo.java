package com.sprint.mission.discodeit.channel.api;

import com.sprint.mission.discodeit.channel.domain.ChannelType;
import java.util.UUID;

public record ChannelInfo(
    UUID id,
    ChannelType type,
    String name
) { }
