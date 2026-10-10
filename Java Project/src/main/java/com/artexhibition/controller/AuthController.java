package com.artexhibition.controller;

import com.artexhibition.dto.ApiResponse;
import com.artexhibition.dto.AuthDto;
import com.artexhibition.model.User;
import com.artexhibition.security.CustomUserDetails;
import com.artexhibition.security.SecurityUtils;
import com.artexhibition.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;

    public AuthController(UserService userService, AuthenticationManager authenticationManager) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthDto.UserSummary>> register(
            @Valid @RequestBody AuthDto.RegisterRequest request,
            HttpServletRequest httpRequest
    ) {
        User user = userService.registerUser(request);

        // Auto login upon registration
        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(
                user.getEmail(), request.getPassword()
        );
        Authentication auth = authenticationManager.authenticate(token);
        SecurityContext sc = SecurityContextHolder.getContext();
        sc.setAuthentication(auth);
        HttpSession session = httpRequest.getSession(true);
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, sc);

        return ResponseEntity.ok(ApiResponse.ok("Registration successful", new AuthDto.UserSummary(user)));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthDto.UserSummary>> login(
            @Valid @RequestBody AuthDto.LoginRequest request,
            HttpServletRequest httpRequest
    ) {
        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(
                request.getEmail().trim().toLowerCase(), request.getPassword()
        );
        Authentication auth = authenticationManager.authenticate(token);
        SecurityContext sc = SecurityContextHolder.getContext();
        sc.setAuthentication(auth);
        HttpSession session = httpRequest.getSession(true);
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, sc);

        User user = ((CustomUserDetails) auth.getPrincipal()).getUser();
        return ResponseEntity.ok(ApiResponse.ok("Login successful", new AuthDto.UserSummary(user)));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok(ApiResponse.ok("Logged out successfully", null));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<AuthDto.UserSummary>> getCurrentUser() {
        User currentUser = SecurityUtils.getCurrentUserOrNull();
        if (currentUser == null) {
            return ResponseEntity.ok(ApiResponse.ok("Not authenticated", null));
        }
        // Fetch fresh state from DB
        User user = userService.getUserById(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok("Current user details", new AuthDto.UserSummary(user)));
    }
}
