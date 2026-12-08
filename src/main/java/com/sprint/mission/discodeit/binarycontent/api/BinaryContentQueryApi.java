package com.sprint.mission.discodeit.binarycontent.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BinaryContentQueryApi {

  Optional<BinaryContentInfo> findInfo(UUID binaryContentId);

  List<BinaryContentInfo> findAllInfosByIdIn(List<UUID> binaryContentIds);
}
