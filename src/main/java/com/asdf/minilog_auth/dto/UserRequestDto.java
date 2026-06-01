package com.asdf.minilog_auth.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRequestDto {
    @NonNull private String username;
    @NotNull private String password;
}
