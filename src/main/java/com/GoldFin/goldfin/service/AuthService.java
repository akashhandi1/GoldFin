package com.GoldFin.goldfin.service;

import com.GoldFin.goldfin.dto.auth.AuthResponse;
import com.GoldFin.goldfin.dto.auth.ChangePasswordRequest;
import com.GoldFin.goldfin.dto.auth.ForgotPasswordRequest;
import com.GoldFin.goldfin.dto.auth.LoginRequest;
import com.GoldFin.goldfin.dto.auth.RefreshRequest;
import com.GoldFin.goldfin.dto.auth.RegisterRequest;
import com.GoldFin.goldfin.dto.auth.ResetPasswordRequest;
import com.GoldFin.goldfin.dto.auth.UpdateProfileRequest;
import com.GoldFin.goldfin.dto.auth.UserResponse;
import com.GoldFin.goldfin.entity.User;
import com.GoldFin.goldfin.enums.Role;
import com.GoldFin.goldfin.exception.BadRequestException;
import com.GoldFin.goldfin.exception.DuplicateResourceException;
import com.GoldFin.goldfin.exception.ResourceNotFoundException;
import com.GoldFin.goldfin.repository.UserRepository;
import com.GoldFin.goldfin.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final com.GoldFin.goldfin.security.CustomUserDetailsService userDetailsService;
    private final AuditService auditService;
    private final NotificationService notificationService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager, JwtService jwtService,
                       com.GoldFin.goldfin.security.CustomUserDetailsService userDetailsService,
                       AuditService auditService, NotificationService notificationService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.auditService = auditService;
        this.notificationService = notificationService;
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));

        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", request.username()));
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        auditService.log("LOGIN", "User", user.getId(), "User logged in");
        return buildAuthResponse(user);
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new DuplicateResourceException("Username already taken: " + request.username());
        }
        if (request.email() != null && userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email already registered: " + request.email());
        }
        User user = new User();
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName());
        user.setEmail(request.email());
        user.setPhone(request.phone());
        user.setRole(request.role() == null ? Role.STAFF : request.role());
        user.setEnabled(true);
        userRepository.save(user);

        auditService.log("REGISTER", "User", user.getId(), "New user registered: " + user.getUsername());
        return buildAuthResponse(user);
    }

    public AuthResponse refresh(RefreshRequest request) {
        String token = request.refreshToken();
        if (!jwtService.isRefreshToken(token)) {
            throw new BadRequestException("Invalid or expired refresh token");
        }
        String username = jwtService.extractUsername(token);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
        return buildAuthResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse currentUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
        return toResponse(user);
    }

    @Transactional
    public UserResponse updateProfile(String username, UpdateProfileRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
        if (request.fullName() != null) user.setFullName(request.fullName());
        if (request.email() != null) user.setEmail(request.email());
        if (request.phone() != null) user.setPhone(request.phone());
        if (request.avatarUrl() != null) user.setAvatarUrl(request.avatarUrl());
        userRepository.save(user);
        return toResponse(user);
    }

    @Transactional
    public void changePassword(String username, ChangePasswordRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        auditService.log("CHANGE_PASSWORD", "User", user.getId(), "Password changed");
    }

    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByUsername(request.usernameOrEmail())
                .or(() -> userRepository.findByEmail(request.usernameOrEmail()))
                .orElseThrow(() -> new ResourceNotFoundException("No account found for " + request.usernameOrEmail()));
        String token = UUID.randomUUID().toString();
        user.setResetToken(token);
        user.setResetTokenExpiry(LocalDateTime.now().plusHours(1));
        userRepository.save(user);
        notificationService.sendEmail(user.getEmail(), "GoldFin password reset",
                "Use this token to reset your password (valid 1 hour): " + token);
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        User user = userRepository.findByResetToken(request.token())
                .orElseThrow(() -> new BadRequestException("Invalid reset token"));
        if (user.getResetTokenExpiry() == null || user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Reset token has expired");
        }
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);
        auditService.log("RESET_PASSWORD", "User", user.getId(), "Password reset via token");
    }

    private AuthResponse buildAuthResponse(User user) {
        UserDetails details = userDetailsService.loadUserByUsername(user.getUsername());
        String access = jwtService.generateAccessToken(details, user.getRole().name());
        String refresh = jwtService.generateRefreshToken(details);
        return new AuthResponse(access, refresh, "Bearer", jwtService.getAccessExpirationMs(), toResponse(user));
    }

    private UserResponse toResponse(User u) {
        return new UserResponse(u.getId(), u.getUsername(), u.getFullName(), u.getEmail(),
                u.getPhone(), u.getRole(), u.isEnabled(), u.getAvatarUrl(), u.getLastLogin());
    }
}
