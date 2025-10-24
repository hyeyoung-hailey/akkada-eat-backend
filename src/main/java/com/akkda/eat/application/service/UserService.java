package com.akkda.eat.application.service;

import com.akkda.eat.domain.user.model.User;
import com.akkda.eat.domain.user.value.UserId;
import com.akkda.eat.domain.user.value.UserInfo;
import com.akkda.eat.domain.user.repository.UserRepository;
import com.akkda.eat.domain.user.type.UserRole;
import com.akkda.eat.domain.event.EventRouter;
import com.akkda.eat.exception.BusinessException;
import com.akkda.eat.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EventRouter eventRouter;

    public User registerUser(String email, String password, String name, String phoneNumber, UserRole role) {
        log.info("User registration started for email: {}", email);
        
        if (userRepository.existsByEmail(email)) {
            log.warn("User registration failed - email already exists: {}", email);
            throw BusinessException.of(ErrorCode.USER_EMAIL_DUPLICATE);
        }

        UserId userId = UserId.generate();
        UserInfo userInfo = UserInfo.of(name, phoneNumber);
        
        User user = new User(userId, userInfo, email, passwordEncoder.encode(password), role);

        User savedUser = userRepository.save(user);
        
        // 애그리게이트에서 발행된 이벤트들을 처리
        eventRouter.routeEvents(savedUser.getDomainEvents());
        savedUser.clearDomainEvents();

        log.info("User registration completed successfully - UserId: {}, Email: {}", 
                savedUser.getId().getValue(), savedUser.getEmail());
        return savedUser;
    }

    @Transactional(readOnly = true)
    public User getUserById(String id) {
        log.debug("Getting user by ID: {}", id);
        
        User user = userRepository.findById(UserId.of(id))
                .orElseThrow(() -> {
                    log.warn("User not found with ID: {}", id);
                    return BusinessException.of(ErrorCode.USER_NOT_FOUND);
                });
        
        log.debug("User found - ID: {}, Email: {}, Name: {}", 
                user.getId().getValue(), user.getEmail(), user.getUserInfo().getName());
        return user;
    }

    @Transactional(readOnly = true)
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public User updateUserProfile(String userId, String name, String phoneNumber) {
        User user = getUserById(userId);
        user.updateProfile(name, phoneNumber);
        return userRepository.save(user);
    }

    public void changePassword(String userId, String currentPassword, String newPassword) {
        User user = getUserById(userId);
        user.changePassword(currentPassword, passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public void deactivateUser(String userId) {
        User user = getUserById(userId);
        user.deactivate();
        userRepository.save(user);
    }

    public void activateUser(String userId) {
        User user = getUserById(userId);
        user.activate();
        userRepository.save(user);
    }
}
