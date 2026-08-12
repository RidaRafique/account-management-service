package com.company.accountmanagement.repository;

import com.company.accountmanagement.entity.AppUser;
import com.company.accountmanagement.entity.UserRole;
import com.company.accountmanagement.entity.UserStatus;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.StoredProcedureQuery;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class AppUserRepository {

    @PersistenceContext
    EntityManager em;

    public Optional<AppUser> findByIdOptional(Long userId) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_app_user_find_by_id", AppUser.class);
        query.registerStoredProcedureParameter(1, Long.class, ParameterMode.IN);
        query.setParameter(1, userId);
        query.execute();
        List<AppUser> results = (List<AppUser>) query.getResultList();
        return results.stream().findFirst();
    }

    public Optional<AppUser> findByUsername(String username) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_app_user_find_by_username", AppUser.class);
        query.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        query.setParameter(1, username);
        query.execute();
        List<AppUser> results = (List<AppUser>) query.getResultList();
        return results.stream().findFirst();
    }

    @SuppressWarnings("unchecked")
    public List<AppUser> findByRoleAndStatus(UserRole role, UserStatus status) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_app_user_find_by_role_status", AppUser.class);
        query.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
        query.setParameter(1, role.name());
        query.setParameter(2, status.name());
        query.execute();
        return query.getResultList();
    }

    public boolean existsByRole(UserRole role) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_app_user_exists_by_role");
        query.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(2, Integer.class, ParameterMode.OUT);
        query.setParameter(1, role.name());
        query.execute();
        Object result = query.getOutputParameterValue(2);
        return result instanceof Number && ((Number) result).intValue() != 0;
    }

    public boolean existsByUsernameIgnoreCaseOrEmailIgnoreCase(String username, String email) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_app_user_exists_by_username_or_email");
        query.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(3, Integer.class, ParameterMode.OUT);
        query.setParameter(1, username);
        query.setParameter(2, email);
        query.execute();
        Object result = query.getOutputParameterValue(3);
        return result instanceof Number && ((Number) result).intValue() != 0;
    }

    public long countByRoleAndStatus(UserRole role, UserStatus status) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_app_user_count_by_role_status");
        query.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(3, Long.class, ParameterMode.OUT);
        query.setParameter(1, role.name());
        query.setParameter(2, status.name());
        query.execute();
        return ((Number) query.getOutputParameterValue(3)).longValue();
    }

    // user_id is AUTO_INCREMENT, so a brand-new AppUser always arrives with userId
    // == null.
    public AppUser save(AppUser entity) {
        if (entity.getUserId() == null) {
            return insert(entity);
        }
        return update(entity);
    }

    private AppUser insert(AppUser entity) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_app_user_insert");
        query.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(4, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(5, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(6, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(7, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(8, java.time.LocalDateTime.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(9, java.time.LocalDateTime.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(10, java.time.LocalDateTime.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(11, Long.class, ParameterMode.OUT);

        query.setParameter(1, entity.getUsername());
        query.setParameter(2, entity.getPasswordHash());
        query.setParameter(3, entity.getEmail());
        query.setParameter(4, entity.getPhoneNumber());
        query.setParameter(5, entity.getFullName());
        query.setParameter(6, entity.getRole().name());
        query.setParameter(7, entity.getStatus().name());
        query.setParameter(8, entity.getCreatedAt());
        query.setParameter(9, entity.getUpdatedAt());
        query.setParameter(10, entity.getLastLoginAt());
        query.execute();

        Long generatedId = ((Number) query.getOutputParameterValue(11)).longValue();
        entity.setUserId(generatedId);
        return entity;
    }

    private AppUser update(AppUser entity) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_app_user_update");
        query.registerStoredProcedureParameter(1, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(4, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(5, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(6, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(7, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(8, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(9, java.time.LocalDateTime.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(10, java.time.LocalDateTime.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(11, java.time.LocalDateTime.class, ParameterMode.IN);

        query.setParameter(1, entity.getUserId());
        query.setParameter(2, entity.getUsername());
        query.setParameter(3, entity.getPasswordHash());
        query.setParameter(4, entity.getEmail());
        query.setParameter(5, entity.getPhoneNumber());
        query.setParameter(6, entity.getFullName());
        query.setParameter(7, entity.getRole().name());
        query.setParameter(8, entity.getStatus().name());
        query.setParameter(9, entity.getCreatedAt());
        query.setParameter(10, entity.getUpdatedAt());
        query.setParameter(11, entity.getLastLoginAt());
        query.execute();
        return entity;
    }
}
