package com.company.accountmanagement.repository;

import com.company.accountmanagement.entity.TransactionRequest;
import com.company.accountmanagement.entity.TransactionStatus;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.StoredProcedureQuery;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class TransactionRequestRepository {

    @PersistenceContext
    EntityManager em;

    public Optional<TransactionRequest> findByIdOptional(Long transactionId) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_transaction_request_find_by_id",
                TransactionRequest.class);
        query.registerStoredProcedureParameter(1, Long.class, ParameterMode.IN);
        query.setParameter(1, transactionId);
        query.execute();
        List<TransactionRequest> results = (List<TransactionRequest>) query.getResultList();
        return results.stream().findFirst();
    }

    @SuppressWarnings("unchecked")
    public List<TransactionRequest> findByClientIdOrderByCreatedAtDesc(Long clientId) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_transaction_request_find_by_client_ordered",
                TransactionRequest.class);
        query.registerStoredProcedureParameter(1, Long.class, ParameterMode.IN);
        query.setParameter(1, clientId);
        query.execute();
        return query.getResultList();
    }

    @SuppressWarnings("unchecked")
    public List<TransactionRequest> findByStatus(TransactionStatus status) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_transaction_request_find_by_status",
                TransactionRequest.class);
        query.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        query.setParameter(1, status.name());
        query.execute();
        return query.getResultList();
    }

    @SuppressWarnings("unchecked")
    public List<TransactionRequest> findAllRelatedToClient(Long clientId) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_transaction_request_find_related_to_client",
                TransactionRequest.class);
        query.registerStoredProcedureParameter(1, Long.class, ParameterMode.IN);
        query.setParameter(1, clientId);
        query.execute();
        return query.getResultList();
    }

    @SuppressWarnings("unchecked")
    public List<String> findDistinctTransferRecipientsByClient(Long clientId) {
        StoredProcedureQuery query = em
                .createStoredProcedureQuery("sp_transaction_request_find_distinct_recipients_by_client");
        query.registerStoredProcedureParameter(1, Long.class, ParameterMode.IN);
        query.setParameter(1, clientId);
        query.execute();
        List<Object[]> rows = query.getResultList();
        return rows.stream()
                .map(row -> row[0] != null ? row[0].toString() : null)
                .toList();
    }

    public long countByStatus(TransactionStatus status) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_transaction_request_count_by_status");
        query.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(2, Long.class, ParameterMode.OUT);
        query.setParameter(1, status.name());
        query.execute();
        return ((Number) query.getOutputParameterValue(2)).longValue();
    }

    public TransactionRequest save(TransactionRequest entity) {
        if (entity.getTransactionId() == null) {
            return insert(entity);
        }
        return update(entity);
    }

    private TransactionRequest insert(TransactionRequest entity) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_transaction_request_insert");
        query.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(3, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(4, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(5, BigDecimal.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(6, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(7, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(8, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(9, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(10, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(11, LocalDateTime.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(12, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(13, LocalDateTime.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(14, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(15, LocalDateTime.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(16, LocalDateTime.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(17, LocalDateTime.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(18, Long.class, ParameterMode.OUT);

        query.setParameter(1, entity.getRequestReference());
        query.setParameter(2, entity.getTransactionType().name());
        query.setParameter(3, entity.getFromAccountId());
        query.setParameter(4, entity.getToAccountId());
        query.setParameter(5, entity.getAmount());
        query.setParameter(6, entity.getCurrencyCode());
        query.setParameter(7, entity.getClientId());
        query.setParameter(8, entity.getRequestedBy());
        query.setParameter(9, entity.getStatus().name());
        query.setParameter(10, entity.getEmployeeVerifiedBy());
        query.setParameter(11, entity.getEmployeeVerifiedAt());
        query.setParameter(12, entity.getAdminApprovedBy());
        query.setParameter(13, entity.getAdminApprovedAt());
        query.setParameter(14, entity.getRejectionReason());
        query.setParameter(15, entity.getCreatedAt());
        query.setParameter(16, entity.getUpdatedAt());
        query.setParameter(17, entity.getExecutedAt());
        query.execute();

        Long generatedId = ((Number) query.getOutputParameterValue(18)).longValue();
        entity.setTransactionId(generatedId);
        return entity;
    }

    private TransactionRequest update(TransactionRequest entity) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_transaction_request_update");
        query.registerStoredProcedureParameter(1, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(4, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(5, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(6, BigDecimal.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(7, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(8, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(9, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(10, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(11, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(12, LocalDateTime.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(13, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(14, LocalDateTime.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(15, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(16, LocalDateTime.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(17, LocalDateTime.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(18, LocalDateTime.class, ParameterMode.IN);

        query.setParameter(1, entity.getTransactionId());
        query.setParameter(2, entity.getRequestReference());
        query.setParameter(3, entity.getTransactionType().name());
        query.setParameter(4, entity.getFromAccountId());
        query.setParameter(5, entity.getToAccountId());
        query.setParameter(6, entity.getAmount());
        query.setParameter(7, entity.getCurrencyCode());
        query.setParameter(8, entity.getClientId());
        query.setParameter(9, entity.getRequestedBy());
        query.setParameter(10, entity.getStatus().name());
        query.setParameter(11, entity.getEmployeeVerifiedBy());
        query.setParameter(12, entity.getEmployeeVerifiedAt());
        query.setParameter(13, entity.getAdminApprovedBy());
        query.setParameter(14, entity.getAdminApprovedAt());
        query.setParameter(15, entity.getRejectionReason());
        query.setParameter(16, entity.getCreatedAt());
        query.setParameter(17, entity.getUpdatedAt());
        query.setParameter(18, entity.getExecutedAt());
        query.execute();
        return entity;
    }
}
