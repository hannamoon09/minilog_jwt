package com.asdf.minilog_auth.dto;

import lombok.Builder;
import lombok.Data;
import lombok.NonNull;

@Data
@Builder
public class AuthenticationResponseDto {
    @NonNull private String jwt;
}
