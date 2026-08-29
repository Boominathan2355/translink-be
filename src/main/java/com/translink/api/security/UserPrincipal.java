package com.translink.api.security;

import com.translink.api.model.Permission;
import com.translink.api.model.Role;
import com.translink.api.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.*;

public class UserPrincipal implements UserDetails {

    private String id;
    private String tenantId;
    private String email;
    private String name;
    private String password;
    private Collection<? extends GrantedAuthority> authorities;
    private List<String> permissions;

    public UserPrincipal(String id, String tenantId, String email, String name, String password,
                         Collection<? extends GrantedAuthority> authorities, List<String> permissions) {
        this.id = id;
        this.tenantId = tenantId;
        this.email = email;
        this.name = name;
        this.password = password;
        this.authorities = authorities;
        this.permissions = permissions;
    }

    public static UserPrincipal create(User user) {
        Set<GrantedAuthority> authorities = new HashSet<>();
        List<String> permissionCodes = new ArrayList<>();

        for (Role role : user.getRoles()) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getName().toUpperCase().replace(" ", "_")));
            for (Permission p : role.getPermissions()) {
                authorities.add(new SimpleGrantedAuthority(p.getCode()));
                if (!permissionCodes.contains(p.getCode())) {
                    permissionCodes.add(p.getCode());
                }
            }
        }

        return new UserPrincipal(
            user.getId(),
            user.getTenantId(),
            user.getEmail(),
            user.getName(),
            user.getPasswordHash(),
            authorities,
            permissionCodes
        );
    }

    public String getId() { return id; }
    public String getTenantId() { return tenantId; }
    public String getName() { return name; }
    public List<String> getPermissions() { return permissions; }

    @Override
    public String getUsername() { return email; }

    @Override
    public String getPassword() { return password; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }
}
