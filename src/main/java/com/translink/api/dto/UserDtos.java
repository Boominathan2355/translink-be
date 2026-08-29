package com.translink.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public class UserDtos {

    public static class CreateUserRequest {
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        private String email;

        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must not exceed 100 characters")
        private String name;

        private String mobile;

        @Size(min = 8, message = "Password must be at least 8 characters")
        private String password;

        private Set<String> roleIds;

        public CreateUserRequest() {}

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getMobile() { return mobile; }
        public void setMobile(String mobile) { this.mobile = mobile; }

        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }

        public Set<String> getRoleIds() { return roleIds; }
        public void setRoleIds(Set<String> roleIds) { this.roleIds = roleIds; }
    }

    public static class UpdateUserRequest {
        @Size(max = 100, message = "Name must not exceed 100 characters")
        private String name;

        private String mobile;

        private String status;

        private Set<String> roleIds;

        public UpdateUserRequest() {}

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getMobile() { return mobile; }
        public void setMobile(String mobile) { this.mobile = mobile; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public Set<String> getRoleIds() { return roleIds; }
        public void setRoleIds(Set<String> roleIds) { this.roleIds = roleIds; }
    }

    public static class UserResponseDto {
        private String id;
        private String tenantId;
        private String email;
        private String name;
        private String mobile;
        private String status;
        private boolean mfaEnabled;
        private LocalDateTime lastLoginAt;
        private LocalDateTime createdAt;
        private List<String> roles;

        public UserResponseDto() {}

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getTenantId() { return tenantId; }
        public void setTenantId(String tenantId) { this.tenantId = tenantId; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getMobile() { return mobile; }
        public void setMobile(String mobile) { this.mobile = mobile; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public boolean isMfaEnabled() { return mfaEnabled; }
        public void setMfaEnabled(boolean mfaEnabled) { this.mfaEnabled = mfaEnabled; }

        public LocalDateTime getLastLoginAt() { return lastLoginAt; }
        public void setLastLoginAt(LocalDateTime lastLoginAt) { this.lastLoginAt = lastLoginAt; }

        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

        public List<String> getRoles() { return roles; }
        public void setRoles(List<String> roles) { this.roles = roles; }
    }
}
