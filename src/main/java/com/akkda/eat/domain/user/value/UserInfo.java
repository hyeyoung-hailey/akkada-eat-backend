package com.akkda.eat.domain.user.value;

import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Objects;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode
public class UserInfo {
    
    private String name;
    private String phoneNumber;
    
    public UserInfo(String name, String phoneNumber) {
        this.name = Objects.requireNonNull(name, "Name cannot be null");
        this.phoneNumber = phoneNumber; // 전화번호는 선택사항
    }
    
    public static UserInfo of(String name, String phoneNumber) {
        return new UserInfo(name, phoneNumber);
    }
    
    public void updateProfile(String name, String phoneNumber) {
        this.name = Objects.requireNonNull(name, "Name cannot be null");
        this.phoneNumber = phoneNumber;
    }
}
