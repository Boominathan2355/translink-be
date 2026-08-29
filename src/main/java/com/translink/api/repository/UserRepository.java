package com.translink.api.repository;

import com.translink.api.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    @org.springframework.data.jpa.repository.Query("SELECT COUNT(u) FROM User u JOIN u.roles r WHERE r.id = :roleId")
    long countByRoleId(@org.springframework.data.repository.query.Param("roleId") String roleId);
    Optional<User> findByTenantIdAndEmail(String tenantId, String email);
    Optional<User> findByEmail(String email);

    @Query("SELECT u FROM User u WHERE u.tenantId = :tenantId AND " +
           "(:query IS NULL OR LOWER(u.name) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')) OR LOWER(u.email) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')))")
    Page<User> searchUsers(@Param("tenantId") String tenantId, @Param("query") String query, Pageable pageable);
}
