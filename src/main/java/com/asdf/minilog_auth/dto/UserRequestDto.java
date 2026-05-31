package com.asdf.minilog_auth.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;
import lombok.NonNull;

@Data
@Builder
public class UserRequestDto {
    @NonNull private String username;
    @NotNull private String password;
}
