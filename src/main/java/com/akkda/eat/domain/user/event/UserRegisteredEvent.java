package com.akkda.eat.domain.user.event;

import com.akkda.eat.domain.event.DomainEvent;
import com.akkda.eat.domain.user.type.UserRole;
import lombok.Getter;

@Getter
public class UserRegisteredEvent extends DomainEvent {

    private final String userId;
    private final String email;
    private final String name;
    private final UserRole role;

    public UserRegisteredEvent(Object source, String userId, String email, String name, UserRole role) {
        super(source);
        this.userId = userId;
        this.email = email;
        this.name = name;
        this.role = role;
    }
}
