package com.company.accountmanagement.repository;

import com.company.accountmanagement.entity.Account;
import com.company.accountmanagement.entity.AccountStatus;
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
public class AccountRepository {

    @PersistenceContext
    EntityManager em;

    public Optional<Account> findByIdOptional(Long accountId) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_account_find_by_id", Account.class);
        query.registerStoredProcedureParameter(1, Long.class, ParameterMode.IN);
        query.setParameter(1, accountId);
        query.execute();
        List<Account> results = (List<Account>) query.getResultList();
        return results.stream().findFirst();
    }

    public Optional<Account> findByAccountNumber(String accountNumber) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_account_find_by_account_number", Account.class);
        query.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        query.setParameter(1, accountNumber);
        query.execute();
        List<Account> results = (List<Account>) query.getResultList();
        return results.stream().findFirst();
    }

    @SuppressWarnings("unchecked")
    public List<Account> findByClientId(Long clientId) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_account_find_by_client_id", Account.class);
        query.registerStoredProcedureParameter(1, Long.class, ParameterMode.IN);
        query.setParameter(1, clientId);
        query.execute();
        return query.getResultList();
    }

    @SuppressWarnings("unchecked")
    public List<Account> findByStatus(AccountStatus status) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_account_find_by_status", Account.class);
        query.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        query.setParameter(1, status.name());
        query.execute();
        return query.getResultList();
    }

    @SuppressWarnings("unchecked")
    public List<Account> findByClientIdAndStatus(Long clientId, AccountStatus status) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_account_find_by_client_id_and_status",
                Account.class);
        query.registerStoredProcedureParameter(1, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
        query.setParameter(1, clientId);
        query.setParameter(2, status.name());
        query.execute();
        return query.getResultList();
    }

    public void deactivateActiveAccountsByClientId(Long clientId) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_account_deactivate_active_by_client");
        query.registerStoredProcedureParameter(1, Long.class, ParameterMode.IN);
        query.setParameter(1, clientId);
        query.execute();
    }

    public long countByStatus(AccountStatus status) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_account_count_by_status");
        query.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(2, Long.class, ParameterMode.OUT);
        query.setParameter(1, status.name());
        query.execute();
        return ((Number) query.getOutputParameterValue(2)).longValue();
    }

    public long countExcludingStatuses(AccountStatus first, AccountStatus second) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_account_count_excluding_statuses");
        query.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(3, Long.class, ParameterMode.OUT);
        query.setParameter(1, first.name());
        query.setParameter(2, second.name());
        query.execute();
        return ((Number) query.getOutputParameterValue(3)).longValue();
    }

    public Account save(Account entity) {
        if (entity.getAccountId() == null) {
            return insert(entity);
        }
        return update(entity);
    }

    private Account insert(Account entity) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_account_insert");
        query.registerStoredProcedureParameter(1, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(2, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(4, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(5, BigDecimal.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(6, BigDecimal.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(7, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(8, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(9, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(10, LocalDateTime.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(11, LocalDateTime.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(12, LocalDateTime.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(13, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(14, Long.class, ParameterMode.OUT);

        query.setParameter(1, entity.getClientId());
        query.setParameter(2, entity.getAccountNumber());
        query.setParameter(3, entity.getAccountType().name());
        query.setParameter(4, entity.getCurrencyCode());
        query.setParameter(5, entity.getAvailableBalance());
        query.setParameter(6, entity.getLedgerBalance());
        query.setParameter(7, entity.getStatus().name());
        query.setParameter(8, entity.getCreatedBy());
        query.setParameter(9, entity.getApprovedBy());
        query.setParameter(10, entity.getApprovedAt());
        query.setParameter(11, entity.getOpenedAt());
        query.setParameter(12, entity.getClosedAt());
        query.setParameter(13, entity.getRemarks());
        query.execute();

        Long generatedId = ((Number) query.getOutputParameterValue(14)).longValue();
        entity.setAccountId(generatedId);
        return entity;
    }

    private Account update(Account entity) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_account_update");
        query.registerStoredProcedureParameter(1, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(2, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(3, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(4, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(5, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(6, BigDecimal.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(7, BigDecimal.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(8, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(9, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(10, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(11, LocalDateTime.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(12, LocalDateTime.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(13, LocalDateTime.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(14, String.class, ParameterMode.IN);

        query.setParameter(1, entity.getAccountId());
        query.setParameter(2, entity.getClientId());
        query.setParameter(3, entity.getAccountNumber());
        query.setParameter(4, entity.getAccountType().name());
        query.setParameter(5, entity.getCurrencyCode());
        query.setParameter(6, entity.getAvailableBalance());
        query.setParameter(7, entity.getLedgerBalance());
        query.setParameter(8, entity.getStatus().name());
        query.setParameter(9, entity.getCreatedBy());
        query.setParameter(10, entity.getApprovedBy());
        query.setParameter(11, entity.getApprovedAt());
        query.setParameter(12, entity.getOpenedAt());
        query.setParameter(13, entity.getClosedAt());
        query.setParameter(14, entity.getRemarks());
        query.execute();
        return entity;
    }
}
