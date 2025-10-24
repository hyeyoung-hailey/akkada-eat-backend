package com.akkda.eat.domain.user.model;

import com.akkda.eat.domain.entity.BaseAggregateRoot;
import com.akkda.eat.domain.user.value.UserId;
import com.akkda.eat.domain.user.value.UserInfo;
import com.akkda.eat.domain.user.value.UserAddress;
import com.akkda.eat.domain.user.event.UserRegisteredEvent;
import com.akkda.eat.domain.user.type.UserRole;
import com.akkda.eat.domain.user.type.UserStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseAggregateRoot {

    @EmbeddedId
    private UserId userId;
    
    @Embedded
    private UserInfo userInfo;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role = UserRole.CUSTOMER;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserStatus status = UserStatus.ACTIVE;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private List<UserAddress> addresses = new ArrayList<>();

    public User(UserId userId, UserInfo userInfo, String email, String password, UserRole role) {
        this.userId = Objects.requireNonNull(userId, "User ID cannot be null");
        this.userInfo = Objects.requireNonNull(userInfo, "User info cannot be null");
        this.email = Objects.requireNonNull(email, "Email cannot be null");
        this.password = Objects.requireNonNull(password, "Password cannot be null");
        this.role = role != null ? role : UserRole.CUSTOMER;
        
        // 이메일 형식 검증
        if (!isValidEmail(email)) {
            throw new IllegalArgumentException("Invalid email format");
        }
        
        // 사용자 등록 이벤트 발행
        addDomainEvent(new UserRegisteredEvent(this, this.userId.getValue(), this.email, 
                this.userInfo.getName(), this.role));
    }

    public void updateProfile(String name, String phoneNumber) {
        this.userInfo.updateProfile(name, phoneNumber);
    }

    public void changePassword(String currentPassword, String newPassword) {
        Objects.requireNonNull(currentPassword, "Current password cannot be null");
        Objects.requireNonNull(newPassword, "New password cannot be null");
        
        if (!this.password.equals(currentPassword)) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        
        if (newPassword.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters long");
        }
        
        this.password = newPassword;
    }

    public void deactivate() {
        if (this.status == UserStatus.INACTIVE) {
            throw new IllegalStateException("User is already inactive");
        }
        this.status = UserStatus.INACTIVE;
    }

    public void activate() {
        if (this.status == UserStatus.ACTIVE) {
            throw new IllegalStateException("User is already active");
        }
        this.status = UserStatus.ACTIVE;
    }

    public boolean isActive() {
        return this.status == UserStatus.ACTIVE;
    }

    public boolean canLogin() {
        return isActive() && password != null && !password.isEmpty();
    }

    public void addAddress(UserAddress address) {
        Objects.requireNonNull(address, "Address cannot be null");
        
        // 기본 주소가 없으면 첫 번째 주소를 기본 주소로 설정
        if (addresses.isEmpty()) {
            address.setAsDefault();
        }
        
        this.addresses.add(address);
        address.setUserId(userId.getValue());
    }

    public void removeAddress(UserAddress address) {
        Objects.requireNonNull(address, "Address cannot be null");
        
        if (address.isDefault() && addresses.size() > 1) {
            throw new IllegalStateException("Cannot remove default address when other addresses exist");
        }
        
        this.addresses.remove(address);
    }

    public void setDefaultAddress(UserAddress address) {
        Objects.requireNonNull(address, "Address cannot be null");
        
        if (!addresses.contains(address)) {
            throw new IllegalArgumentException("Address does not belong to this user");
        }
        
        // 기존 기본 주소 해제
        addresses.stream()
                .filter(UserAddress::isDefault)
                .forEach(UserAddress::unsetDefault);
        
        // 새 기본 주소 설정
        address.setAsDefault();
    }

    private boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$");
    }

    public UserId getId() {
        return userId;
    }
}
