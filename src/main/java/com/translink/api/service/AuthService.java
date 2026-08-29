package com.translink.api.service;

import com.translink.api.dto.AuthDtos.*;
import com.translink.api.exception.BadRequestException;
import com.translink.api.model.Permission;
import com.translink.api.model.Role;
import com.translink.api.model.User;
import com.translink.api.repository.DriverRepository;
import com.translink.api.repository.UserRepository;
import com.translink.api.repository.VehicleOwnerRepository;
import com.translink.api.security.JwtTokenProvider;
import com.translink.api.security.UserPrincipal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;
    private final DriverRepository driverRepository;
    private final VehicleOwnerRepository ownerRepository;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtTokenProvider tokenProvider,
                       UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuditService auditService,
                       DriverRepository driverRepository,
                       VehicleOwnerRepository ownerRepository) {
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
        this.driverRepository = driverRepository;
        this.ownerRepository = ownerRepository;
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        String jwt = tokenProvider.generateToken(principal);

        userRepository.findById(principal.getId()).ifPresent(u -> {
            u.setLastLoginAt(LocalDateTime.now());
            userRepository.save(u);
        });

        AuthUserDto userDto = new AuthUserDto(
            principal.getId(),
            principal.getUsername(),
            principal.getName(),
            principal.getTenantId(),
            principal.getPermissions()
        );

        auditService.log("auth.login", "POST", "/api/v1/auth/login", "User", principal.getId(), null, null, 200);

        return new LoginResponse(jwt, userDto);
    }

    public AuthUserDto getCurrentUser(UserPrincipal principal) {
        User user = userRepository.findById(principal.getId())
            .orElseThrow(() -> new BadRequestException("User not found"));

        List<String> permissions = new ArrayList<>();
        for (Role role : user.getRoles()) {
            for (Permission p : role.getPermissions()) {
                if (!permissions.contains(p.getCode())) {
                    permissions.add(p.getCode());
                }
            }
        }

        AuthUserDto dto = new AuthUserDto(user.getId(), user.getEmail(), user.getName(), user.getTenantId(), permissions);
        // Tell the client which portal this account belongs to. Absent for staff.
        driverRepository.findByTenantIdAndLinkedUserId(user.getTenantId(), user.getId())
            .ifPresent(d -> dto.setDriverId(d.getId()));
        ownerRepository.findByTenantIdAndLinkedUserId(user.getTenantId(), user.getId())
            .ifPresent(o -> dto.setOwnerId(o.getId()));
        return dto;
    }

    @Transactional
    public void changePassword(UserPrincipal principal, ChangePasswordRequest req) {
        User user = userRepository.findById(principal.getId())
            .orElseThrow(() -> new BadRequestException("User not found"));

        if (!passwordEncoder.matches(req.getCurrentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password does not match", "INVALID_PASSWORD");
        }

        String newPassword = req.getNewPassword();
        if (newPassword.length() < 8) {
            throw new BadRequestException("Password must be at least 8 characters", "WEAK_PASSWORD");
        }
        if (!newPassword.matches(".*[A-Z].*")) {
            throw new BadRequestException("Password must contain at least one uppercase letter", "WEAK_PASSWORD");
        }
        if (!newPassword.matches(".*[a-z].*")) {
            throw new BadRequestException("Password must contain at least one lowercase letter", "WEAK_PASSWORD");
        }
        if (!newPassword.matches(".*\\d.*")) {
            throw new BadRequestException("Password must contain at least one digit", "WEAK_PASSWORD");
        }
        if (!newPassword.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*")) {
            throw new BadRequestException("Password must contain at least one special character", "WEAK_PASSWORD");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        auditService.log("auth.change_password", "POST", "/api/v1/auth/change-password", "User", user.getId(), null, null, 200);
    }
}
