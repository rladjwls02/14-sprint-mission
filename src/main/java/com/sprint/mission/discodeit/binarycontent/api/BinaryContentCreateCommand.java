package com.sprint.mission.discodeit.binarycontent.api;

public record BinaryContentCreateCommand(
    String fileName,
    String contentType,
    byte[] bytes
) {
}
