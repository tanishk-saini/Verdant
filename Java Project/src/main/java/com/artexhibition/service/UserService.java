package com.artexhibition.service;

import com.artexhibition.dto.AuthDto;
import com.artexhibition.dto.UserDto;
import com.artexhibition.exception.BadRequestException;
import com.artexhibition.exception.ResourceNotFoundException;
import com.artexhibition.model.Role;
import com.artexhibition.model.User;
import com.artexhibition.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User registerUser(AuthDto.RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (normalizedEmail.isEmpty()) {
            throw new BadRequestException("Email address is required.");
        }
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new BadRequestException("An account with this email address already exists.");
        }

        Role role = request.getRole();
        if (role == Role.ROLE_ADMIN) {
            throw new BadRequestException("Admin accounts cannot be registered publicly.");
        }
        if (role == null) {
            role = Role.ROLE_COLLECTOR;
        }

        String password = request.getPassword();
        if (password == null || password.length() < 6) {
            throw new BadRequestException("Password must be at least 6 characters.");
        }
        if (password.chars().allMatch(Character::isWhitespace)) {
            throw new BadRequestException("Password cannot be only whitespace.");
        }

        String fullName = request.getFullName();
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new BadRequestException("Full name is required.");
        }

        User user = new User();
        user.setFullName(fullName.trim());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        user.setBio(request.getBio());
        user.setLocation(request.getLocation());
        user.setWebsite(request.getWebsite());
        user.setActive(true);
        user.setCreatedAt(LocalDateTime.now());

        return userRepository.save(user);
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    public List<User> getArtists() {
        return userRepository.findByRole(Role.ROLE_ARTIST);
    }

    @Transactional
    public User updateProfile(User currentUser, UserDto.UpdateProfileRequest request) {
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName().trim());
        }
        if (request.getBio() != null) {
            user.setBio(request.getBio());
        }
        if (request.getAvatarUrl() != null) {
            user.setAvatarUrl(request.getAvatarUrl());
        }
        if (request.getLocation() != null) {
            user.setLocation(request.getLocation());
        }
        if (request.getWebsite() != null) {
            user.setWebsite(request.getWebsite());
        }
        if (request.getNewPassword() != null && !request.getNewPassword().isBlank()) {
            if (request.getNewPassword().length() < 6) {
                throw new BadRequestException("New password must be at least 6 characters");
            }
            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        }
        user.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    // Admin methods
    public Page<User> searchUsers(String query, Role role, Pageable pageable) {
        return userRepository.searchUsers(query, role, pageable);
    }

    @Transactional
    public User adminUpdateUser(Long userId, UserDto.AdminUserUpdateRequest request) {
        User user = getUserById(userId);
        if (request.getRole() != null) {
            user.setRole(request.getRole());
        }
        if (request.getActive() != null) {
            user.setActive(request.getActive());
        }
        user.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }
}
