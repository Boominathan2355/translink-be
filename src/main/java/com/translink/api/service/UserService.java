package com.translink.api.service;

import com.translink.api.dto.UserDtos.*;
import com.translink.api.exception.BadRequestException;
import com.translink.api.exception.ResourceNotFoundException;
import com.translink.api.model.Role;
import com.translink.api.model.User;
import com.translink.api.repository.RoleRepository;
import com.translink.api.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    public UserService(UserRepository userRepository, RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder, AuditService auditService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }

    public Page<UserResponseDto> getUsers(String tenantId, String query, Pageable pageable) {
        return userRepository.searchUsers(tenantId, query, pageable).map(this::mapToDto);
    }

    public UserResponseDto getUserById(String tenantId, String id) {
        User user = userRepository.findById(id)
            .filter(u -> u.getTenantId().equals(tenantId))
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        return mapToDto(user);
    }

    @Transactional
    public UserResponseDto createUser(String tenantId, CreateUserRequest req) {
        if (userRepository.findByTenantIdAndEmail(tenantId, req.getEmail()).isPresent()) {
            throw new BadRequestException("User with email already exists: " + req.getEmail(), "DUPLICATE_EMAIL");
        }

        User user = new User(
            tenantId,
            req.getEmail(),
            req.getName(),
            req.getMobile(),
            req.getPassword() != null ? passwordEncoder.encode(req.getPassword()) : passwordEncoder.encode("Default@123")
        );

        if (req.getRoleIds() != null && !req.getRoleIds().isEmpty()) {
            Set<Role> roles = new HashSet<>(roleRepository.findAllById(req.getRoleIds()));
            user.setRoles(roles);
        }

        User saved = userRepository.save(user);
        auditService.log("user.create", "POST", "/api/v1/users", "User", saved.getId(), null, saved, 201);
        return mapToDto(saved);
    }

    @Transactional
    public UserResponseDto updateUser(String tenantId, String id, UpdateUserRequest req) {
        User user = userRepository.findById(id)
            .filter(u -> u.getTenantId().equals(tenantId))
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));

        if (req.getName() != null) user.setName(req.getName());
        if (req.getMobile() != null) user.setMobile(req.getMobile());
        if (req.getStatus() != null) user.setStatus(req.getStatus());

        if (req.getRoleIds() != null) {
            Set<Role> roles = new HashSet<>(roleRepository.findAllById(req.getRoleIds()));
            user.setRoles(roles);
        }

        User updated = userRepository.save(user);
        auditService.log("user.update", "PATCH", "/api/v1/users/" + id, "User", id, null, updated, 200);
        return mapToDto(updated);
    }

    private UserResponseDto mapToDto(User u) {
        UserResponseDto dto = new UserResponseDto();
        dto.setId(u.getId());
        dto.setTenantId(u.getTenantId());
        dto.setEmail(u.getEmail());
        dto.setName(u.getName());
        dto.setMobile(u.getMobile());
        dto.setStatus(u.getStatus());
        dto.setMfaEnabled(u.isMfaEnabled());
        dto.setLastLoginAt(u.getLastLoginAt());
        dto.setCreatedAt(u.getCreatedAt());
        dto.setRoles(u.getRoles().stream().map(Role::getName).collect(Collectors.toList()));
        return dto;
    }
}
