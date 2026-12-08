package com.sprint.mission.discodeit.binarycontent.api;

import java.util.UUID;

public interface BinaryContentCommandApi {

  BinaryContentInfo create(BinaryContentCreateCommand command);

  void delete(UUID binaryContentId);
}
