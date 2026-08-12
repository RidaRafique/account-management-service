package com.company.accountmanagement.repository;

import com.company.accountmanagement.entity.TransactionApproval;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.StoredProcedureQuery;

import java.time.LocalDateTime;

@ApplicationScoped
public class TransactionApprovalRepository {

    @PersistenceContext
    EntityManager em;

    public TransactionApproval save(TransactionApproval entity) {
        if (entity.getApprovalId() == null) {
            return insert(entity);
        }
        return update(entity);
    }

    private TransactionApproval insert(TransactionApproval entity) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_transaction_approval_insert");
        query.registerStoredProcedureParameter(1, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(2, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(4, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(5, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(6, LocalDateTime.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(7, Long.class, ParameterMode.OUT);

        query.setParameter(1, entity.getTransactionId());
        query.setParameter(2, entity.getApprovedBy());
        query.setParameter(3, entity.getApprovalLevel().name());
        query.setParameter(4, entity.getDecision().name());
        query.setParameter(5, entity.getRemarks());
        query.setParameter(6, entity.getApprovedAt());
        query.execute();

        Long generatedId = ((Number) query.getOutputParameterValue(7)).longValue();
        entity.setApprovalId(generatedId);
        return entity;
    }

    private TransactionApproval update(TransactionApproval entity) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_transaction_approval_update");
        query.registerStoredProcedureParameter(1, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(2, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(3, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(4, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(5, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(6, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(7, LocalDateTime.class, ParameterMode.IN);

        query.setParameter(1, entity.getApprovalId());
        query.setParameter(2, entity.getTransactionId());
        query.setParameter(3, entity.getApprovedBy());
        query.setParameter(4, entity.getApprovalLevel().name());
        query.setParameter(5, entity.getDecision().name());
        query.setParameter(6, entity.getRemarks());
        query.setParameter(7, entity.getApprovedAt());
        query.execute();
        return entity;
    }
}
