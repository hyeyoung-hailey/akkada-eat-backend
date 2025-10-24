package com.akkda.eat.api.dto.auth;

import com.akkda.eat.domain.user.type.UserRole;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RegisterResponse {
    private String id;
    private String email;
    private String name;
    private String phoneNumber;
    private UserRole role;
}
