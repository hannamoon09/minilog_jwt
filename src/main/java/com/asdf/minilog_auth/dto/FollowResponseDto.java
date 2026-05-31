package com.asdf.minilog_auth.dto;

import lombok.Builder;
import lombok.Data;
import lombok.NonNull;

@Data
@Builder
public class FollowResponseDto {
    @NonNull private Long followerId;
    @NonNull private Long followeeId;
}
