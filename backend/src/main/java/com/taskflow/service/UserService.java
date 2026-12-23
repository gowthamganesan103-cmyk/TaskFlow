package com.taskflow.service;

import com.taskflow.dto.UpdateProfileRequest;
import com.taskflow.dto.UserProfileResponse;
import com.taskflow.entity.User;
import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found."));
    }

    public UserProfileResponse getCurrentProfile() {
        return toProfileResponse(getCurrentUser());
    }

    @Transactional
    public UserProfileResponse updateProfile(UpdateProfileRequest request) {
        User user = getCurrentUser();
        user.setName(request.name().trim());
        if (request.accountType() != null && !request.accountType().isBlank()) {
            user.setAccountType(request.accountType().trim());
        }
        User updated = userRepository.save(user);
        return toProfileResponse(updated);
    }

    public UserProfileResponse toProfileResponse(User user) {
        return new UserProfileResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getAccountType(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
