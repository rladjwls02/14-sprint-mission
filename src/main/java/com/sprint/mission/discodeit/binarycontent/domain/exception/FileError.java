package com.sprint.mission.discodeit.binarycontent.domain.exception;

import com.sprint.mission.discodeit.binarycontent.domain.BinaryContentErrorCode;
import com.sprint.mission.discodeit.global.common.exception.DiscodeitException;

public class FileError extends DiscodeitException {

  public FileError() {
    super(BinaryContentErrorCode.ERROR_FILES_STORE);
  }
}
