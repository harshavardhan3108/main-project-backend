package com.app.template.service;

import com.app.template.dto.AuthDtos.UserResponse;
import com.app.template.dto.RestaurantDtos.CreateStaffRequest;
import com.app.template.entity.Role;
import com.app.template.entity.UserEntity;
import com.app.template.exception.AppException;
import com.app.template.exception.ResourceNotFoundException;
import com.app.template.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StaffService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<UserResponse> listStaff() {
        return userRepository.findByRoleIgnoreCaseOrderByCreatedAtDesc(Role.STAFF.name())
                .stream()
                .map(StaffService::toUserResponse)
                .toList();
    }

    @Transactional
    public UserResponse createStaff(CreateStaffRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new AppException("An account with this email already exists.");
        }
        UserEntity saved = userRepository.save(UserEntity.builder()
                .name(request.name().trim())
                .email(email)
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(Role.STAFF.name())
                .build());
        return toUserResponse(saved);
    }

    @Transactional
    public void deleteStaff(Long id) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Staff account not found."));
        if (!Role.STAFF.name().equalsIgnoreCase(user.getRole())) {
            throw new AppException("Only STAFF accounts can be deleted from this endpoint.");
        }
        userRepository.delete(user);
    }

    private static UserResponse toUserResponse(UserEntity user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole(), user.getCreatedAt());
    }
}
