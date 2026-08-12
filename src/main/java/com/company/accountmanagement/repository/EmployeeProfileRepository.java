package com.company.accountmanagement.repository;

import com.company.accountmanagement.entity.EmployeeProfile;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.StoredProcedureQuery;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class EmployeeProfileRepository {

    @PersistenceContext
    EntityManager em;

    public Optional<EmployeeProfile> findByIdOptional(Long employeeId) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_employee_profile_find_by_id",
                EmployeeProfile.class);
        query.registerStoredProcedureParameter(1, Long.class, ParameterMode.IN);
        query.setParameter(1, employeeId);
        query.execute();
        List<EmployeeProfile> results = (List<EmployeeProfile>) query.getResultList();
        return results.stream().findFirst();
    }

    @SuppressWarnings("unchecked")
    public List<EmployeeProfile> findAllOrderByCreatedAtDesc() {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_employee_profile_find_all_ordered",
                EmployeeProfile.class);
        query.execute();
        return query.getResultList();
    }

    private boolean exists(Long employeeId) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_employee_profile_exists");
        query.registerStoredProcedureParameter(1, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(2, Integer.class, ParameterMode.OUT);
        query.setParameter(1, employeeId);
        query.execute();
        Object result = query.getOutputParameterValue(2);
        return result instanceof Number && ((Number) result).intValue() != 0;
    }

    public EmployeeProfile save(EmployeeProfile entity) {
        if (!exists(entity.getEmployeeId())) {
            return insert(entity);
        }
        return update(entity);
    }

    private EmployeeProfile insert(EmployeeProfile entity) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_employee_profile_insert");
        registerProfileParams(query);

        query.setParameter(1, entity.getEmployeeId());
        query.setParameter(2, entity.getUserId());
        query.setParameter(3, entity.getEmployeeCode());
        query.setParameter(4, entity.getDepartment());
        query.setParameter(5, entity.getJobTitle());
        query.setParameter(6, entity.getManagerId());
        query.setParameter(7, entity.getIsActive());
        query.setParameter(8, entity.getApprovedBy());
        query.setParameter(9, entity.getApprovedAt());
        query.setParameter(10, entity.getHiredAt());
        query.setParameter(11, entity.getCreatedAt());
        query.setParameter(12, entity.getUpdatedAt());
        query.execute();
        return entity;
    }

    private EmployeeProfile update(EmployeeProfile entity) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_employee_profile_update");
        registerProfileParams(query);

        query.setParameter(1, entity.getEmployeeId());
        query.setParameter(2, entity.getUserId());
        query.setParameter(3, entity.getEmployeeCode());
        query.setParameter(4, entity.getDepartment());
        query.setParameter(5, entity.getJobTitle());
        query.setParameter(6, entity.getManagerId());
        query.setParameter(7, entity.getIsActive());
        query.setParameter(8, entity.getApprovedBy());
        query.setParameter(9, entity.getApprovedAt());
        query.setParameter(10, entity.getHiredAt());
        query.setParameter(11, entity.getCreatedAt());
        query.setParameter(12, entity.getUpdatedAt());
        query.execute();
        return entity;
    }

    private void registerProfileParams(StoredProcedureQuery query) {
        query.registerStoredProcedureParameter(1, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(2, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(4, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(5, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(6, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(7, Boolean.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(8, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(9, LocalDateTime.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(10, LocalDateTime.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(11, LocalDateTime.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(12, LocalDateTime.class, ParameterMode.IN);
    }
}
