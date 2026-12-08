package com.sprint.mission.discodeit.channel.web.dto;

public record PublicChannelUpdateRequest(
    String newName,
    String newDescription
) {
}
