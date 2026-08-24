package com.app.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/*Request body for logging in with a username and password. Kept separate from
  UserDto since UserDto's fields (like description) are mandatory and login doesn't need them.*/

@Data
public class LoginRequest {
    //@NotBlank(message = "Username or email is required") - we did a login with username OR email but at api is just username
    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Password is required")
    private String password;
}