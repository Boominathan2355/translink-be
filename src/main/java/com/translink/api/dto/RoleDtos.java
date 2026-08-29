package com.translink.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Set;

public class RoleDtos {

    /** A role plus everything the admin screen needs to render and guard it. */
    public static class RoleDto {
        private String id;
        private String name;
        private String description;
        private boolean isSystem;
        private List<String> permissions;
        /** How many users hold this role — a role in use cannot be deleted. */
        private long userCount;

        public RoleDto() {}

        public RoleDto(String id, String name, String description, boolean isSystem,
                       List<String> permissions, long userCount) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.isSystem = isSystem;
            this.permissions = permissions;
            this.userCount = userCount;
        }

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        @com.fasterxml.jackson.annotation.JsonProperty("isSystem")
        public boolean isSystem() { return isSystem; }

        @com.fasterxml.jackson.annotation.JsonProperty("isSystem")
        public void setSystem(boolean system) { isSystem = system; }

        public List<String> getPermissions() { return permissions; }
        public void setPermissions(List<String> permissions) { this.permissions = permissions; }

        public long getUserCount() { return userCount; }
        public void setUserCount(long userCount) { this.userCount = userCount; }
    }

    public static class PermissionDto {
        private String code;
        private String description;

        public PermissionDto() {}

        public PermissionDto(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    public static class SaveRoleRequest {
        @NotBlank(message = "Role name is required")
        @Size(max = 60, message = "Role name must be 60 characters or fewer")
        private String name;

        @Size(max = 200, message = "Description must be 200 characters or fewer")
        private String description;

        /** Permission codes granted to this role. */
        private Set<String> permissions;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public Set<String> getPermissions() { return permissions; }
        public void setPermissions(Set<String> permissions) { this.permissions = permissions; }
    }
}
