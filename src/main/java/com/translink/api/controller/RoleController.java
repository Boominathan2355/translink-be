package com.translink.api.controller;

import com.translink.api.dto.ApiResponse;
import com.translink.api.dto.RoleDtos.PermissionDto;
import com.translink.api.dto.RoleDtos.RoleDto;
import com.translink.api.dto.RoleDtos.SaveRoleRequest;
import com.translink.api.security.UserPrincipal;
import com.translink.api.service.RoleService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/roles")
// Role editing is privilege editing — admin only, on every verb.
@PreAuthorize("hasAuthority('user:manage') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<RoleDto>>> getRoles(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(roleService.getRoles(principal.getTenantId())));
    }

    /** Catalogue of assignable permissions, for the role editor. */
    @GetMapping("/permissions")
    public ResponseEntity<ApiResponse<List<PermissionDto>>> getPermissions() {
        return ResponseEntity.ok(ApiResponse.ok(roleService.getPermissions()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<RoleDto>> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody SaveRoleRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(roleService.create(principal.getTenantId(), req)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<RoleDto>> update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id,
            @Valid @RequestBody SaveRoleRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(roleService.update(principal.getTenantId(), id, req)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, String>>> delete(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id) {
        roleService.delete(principal.getTenantId(), id);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("message", "Role deleted")));
    }
}
