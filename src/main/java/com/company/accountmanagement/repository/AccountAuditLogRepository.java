package com.company.accountmanagement.repository;

import com.company.accountmanagement.entity.AccountAuditLog;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.StoredProcedureQuery;

import java.time.LocalDateTime;

@ApplicationScoped
public class AccountAuditLogRepository {

    @PersistenceContext
    EntityManager em;

    public AccountAuditLog save(AccountAuditLog entity) {
        if (entity.getAuditId() == null) {
            return insert(entity);
        }
        return update(entity);
    }

    private AccountAuditLog insert(AccountAuditLog entity) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_account_audit_log_insert");
        query.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(2, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(4, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(5, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(6, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(7, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(8, LocalDateTime.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(9, Long.class, ParameterMode.OUT);

        query.setParameter(1, entity.getEntityType().name());
        query.setParameter(2, entity.getEntityId());
        query.setParameter(3, entity.getActionType().name());
        query.setParameter(4, entity.getPerformedBy());
        query.setParameter(5, entity.getPreviousValue());
        query.setParameter(6, entity.getNewValue());
        query.setParameter(7, entity.getRemarks());
        query.setParameter(8, entity.getCreatedAt());
        query.execute();

        Long generatedId = ((Number) query.getOutputParameterValue(9)).longValue();
        entity.setAuditId(generatedId);
        return entity;
    }

    private AccountAuditLog update(AccountAuditLog entity) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_account_audit_log_update");
        query.registerStoredProcedureParameter(1, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(3, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(4, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(5, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(6, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(7, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(8, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(9, LocalDateTime.class, ParameterMode.IN);

        query.setParameter(1, entity.getAuditId());
        query.setParameter(2, entity.getEntityType().name());
        query.setParameter(3, entity.getEntityId());
        query.setParameter(4, entity.getActionType().name());
        query.setParameter(5, entity.getPerformedBy());
        query.setParameter(6, entity.getPreviousValue());
        query.setParameter(7, entity.getNewValue());
        query.setParameter(8, entity.getRemarks());
        query.setParameter(9, entity.getCreatedAt());
        query.execute();
        return entity;
    }
}
