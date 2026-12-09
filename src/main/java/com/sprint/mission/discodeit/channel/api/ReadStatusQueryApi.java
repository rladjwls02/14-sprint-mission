package com.sprint.mission.discodeit.channel.api;

import java.util.List;
import java.util.UUID;

public interface ReadStatusQueryApi {

  List<UUID> findNotifyUserIds(UUID channelId);
}
