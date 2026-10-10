package com.artexhibition.controller;

import com.artexhibition.dto.ApiResponse;
import com.artexhibition.dto.AuthDto;
import com.artexhibition.dto.UserDto;
import com.artexhibition.model.User;
import com.artexhibition.security.SecurityUtils;
import com.artexhibition.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/artists")
    public ResponseEntity<ApiResponse<List<AuthDto.UserSummary>>> getArtists() {
        List<User> artists = userService.getArtists();
        List<AuthDto.UserSummary> list = artists.stream()
                .map(AuthDto.UserSummary::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AuthDto.UserSummary>> getUserProfile(@PathVariable Long id) {
        User user = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.ok(new AuthDto.UserSummary(user)));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<AuthDto.UserSummary>> updateProfile(
            @Valid @RequestBody UserDto.UpdateProfileRequest request
    ) {
        User currentUser = SecurityUtils.getCurrentUser();
        User updated = userService.updateProfile(currentUser, request);
        return ResponseEntity.ok(ApiResponse.ok("Profile updated successfully", new AuthDto.UserSummary(updated)));
    }
}
