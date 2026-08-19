package com.app.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/*What AuthController returns after register/login: the JWT access token plus a
nested UserDetails view of the authenticated user (no password, no internal id).*/

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponseDto {

    private String accessToken;
    private UserDetails user;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UserDetails {
        private String username;
        private String email;
        private String displayName;
        private String avatarUrl;
    }
}