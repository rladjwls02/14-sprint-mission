package com.sprint.mission.discodeit.channel.domain;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReadStatusRepository extends JpaRepository<ReadStatus, UUID> {

  List<ReadStatus> findAllByUserId(UUID userId);

  List<ReadStatus> findAllByChannelId(UUID channelId);

  void deleteAllByChannelId(UUID channelId);

  @Query("SELECT R.userId FROM ReadStatus R WHERE R.channelId = :channelId AND R.notificationEnabled = true")
  List<UUID> findNotifyUserIds(@Param("channelId") UUID channelId);
}
