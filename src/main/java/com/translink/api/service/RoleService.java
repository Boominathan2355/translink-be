package com.translink.api.service;

import com.translink.api.dto.RoleDtos.PermissionDto;
import com.translink.api.dto.RoleDtos.RoleDto;
import com.translink.api.dto.RoleDtos.SaveRoleRequest;
import com.translink.api.exception.BadRequestException;
import com.translink.api.exception.ResourceNotFoundException;
import com.translink.api.model.Permission;
import com.translink.api.model.Role;
import com.translink.api.repository.PermissionRepository;
import com.translink.api.repository.RoleRepository;
import com.translink.api.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RoleService {

    /**
     * The super-user role is immutable. Editing it is the one change that can
     * lock every administrator out of the system.
     */
    private static final String LOCKED_ROLE = "System Admin";

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;

    public RoleService(RoleRepository roleRepository,
                       PermissionRepository permissionRepository,
                       UserRepository userRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.userRepository = userRepository;
    }

    public List<RoleDto> getRoles(String tenantId) {
        return roleRepository.findByTenantId(tenantId).stream()
            .sorted(Comparator.comparing(Role::getName))
            .map(this::toDto)
            .collect(Collectors.toList());
    }

    /** Every permission the system knows about — the source for the picker. */
    public List<PermissionDto> getPermissions() {
        return permissionRepository.findAll().stream()
            .sorted(Comparator.comparing(Permission::getCode))
            .map(p -> new PermissionDto(p.getCode(), p.getDescription()))
            .collect(Collectors.toList());
    }

    @Transactional
    public RoleDto create(String tenantId, SaveRoleRequest req) {
        String name = req.getName().trim();
        roleRepository.findByTenantIdAndName(tenantId, name).ifPresent(r -> {
            throw new BadRequestException("A role named \"" + name + "\" already exists");
        });

        Role role = new Role(tenantId, name, req.getDescription(), false);
        role.setPermissions(resolve(req.getPermissions()));
        return toDto(roleRepository.save(role));
    }

    @Transactional
    public RoleDto update(String tenantId, String id, SaveRoleRequest req) {
        Role role = load(tenantId, id);
        if (LOCKED_ROLE.equals(role.getName())) {
            throw new BadRequestException("The " + LOCKED_ROLE + " role cannot be modified");
        }

        String name = req.getName().trim();
        if (!role.isSystem()) {
            // Built-in roles keep their names; the seeder looks them up by name.
            roleRepository.findByTenantIdAndName(tenantId, name)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new BadRequestException("A role named \"" + name + "\" already exists");
                });
            role.setName(name);
            role.setDescription(req.getDescription());
        }
        role.setPermissions(resolve(req.getPermissions()));
        role.setUpdatedAt(java.time.LocalDateTime.now());
        return toDto(roleRepository.save(role));
    }

    @Transactional
    public void delete(String tenantId, String id) {
        Role role = load(tenantId, id);
        if (role.isSystem()) {
            throw new BadRequestException("Built-in roles cannot be deleted");
        }
        long assigned = userRepository.countByRoleId(id);
        if (assigned > 0) {
            throw new BadRequestException(
                "This role is assigned to " + assigned + " user" + (assigned == 1 ? "" : "s") + " — reassign them first");
        }
        roleRepository.delete(role);
    }

    private Role load(String tenantId, String id) {
        return roleRepository.findById(id)
            .filter(r -> r.getTenantId().equals(tenantId))
            .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + id));
    }

    /** Turns permission codes into entities, rejecting anything unrecognised. */
    private Set<Permission> resolve(Set<String> codes) {
        if (codes == null || codes.isEmpty()) return new HashSet<>();
        List<Permission> found = permissionRepository.findByCodeIn(codes);
        if (found.size() != codes.size()) {
            Set<String> known = found.stream().map(Permission::getCode).collect(Collectors.toSet());
            List<String> unknown = codes.stream().filter(c -> !known.contains(c)).sorted().toList();
            throw new BadRequestException("Unknown permission(s): " + String.join(", ", unknown));
        }
        return new HashSet<>(found);
    }

    private RoleDto toDto(Role role) {
        List<String> codes = role.getPermissions().stream()
            .map(Permission::getCode)
            .sorted()
            .collect(Collectors.toList());
        return new RoleDto(role.getId(), role.getName(), role.getDescription(), role.isSystem(),
            codes, userRepository.countByRoleId(role.getId()));
    }
}
