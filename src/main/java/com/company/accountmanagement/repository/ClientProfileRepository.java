package com.company.accountmanagement.repository;

import com.company.accountmanagement.entity.ClientProfile;
import com.company.accountmanagement.entity.KycStatus;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.StoredProcedureQuery;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class ClientProfileRepository {

    @PersistenceContext
    EntityManager em;

    public Optional<ClientProfile> findByIdOptional(Long clientId) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_client_profile_find_by_id", ClientProfile.class);
        query.registerStoredProcedureParameter(1, Long.class, ParameterMode.IN);
        query.setParameter(1, clientId);
        query.execute();
        List<ClientProfile> results = (List<ClientProfile>) query.getResultList();
        return results.stream().findFirst();
    }

    @SuppressWarnings("unchecked")
    public List<ClientProfile> findByKycStatus(KycStatus kycStatus) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_client_profile_find_by_kyc_status",
                ClientProfile.class);
        query.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        query.setParameter(1, kycStatus.name());
        query.execute();
        return query.getResultList();
    }

    @SuppressWarnings("unchecked")
    public List<ClientProfile> findAllOrderByCreatedAtDesc() {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_client_profile_find_all_ordered",
                ClientProfile.class);
        query.execute();
        return query.getResultList();
    }

    public long countByKycStatus(KycStatus kycStatus) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_client_profile_count_by_kyc_status");
        query.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(2, Long.class, ParameterMode.OUT);
        query.setParameter(1, kycStatus.name());
        query.execute();
        return ((Number) query.getOutputParameterValue(2)).longValue();
    }

    private boolean exists(Long clientId) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_client_profile_exists");
        query.registerStoredProcedureParameter(1, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(2, Integer.class, ParameterMode.OUT);
        query.setParameter(1, clientId);
        query.execute();
        Object result = query.getOutputParameterValue(2);
        return result instanceof Number && ((Number) result).intValue() != 0;
    }

    public ClientProfile save(ClientProfile entity) {
        if (!exists(entity.getClientId())) {
            return insert(entity);
        }
        return update(entity);
    }

    private ClientProfile insert(ClientProfile entity) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_client_profile_insert");
        registerProfileParams(query, true);

        query.setParameter(1, entity.getClientId());
        query.setParameter(2, entity.getUserId());
        query.setParameter(3, entity.getDateOfBirth());
        query.setParameter(4, entity.getNationalId());
        query.setParameter(5, entity.getAddressLine1());
        query.setParameter(6, entity.getAddressLine2());
        query.setParameter(7, entity.getCity());
        query.setParameter(8, entity.getBranchCode());
        query.setParameter(9, entity.getBranchName());
        query.setParameter(10, entity.getKycStatus().name());
        query.setParameter(11, entity.getCreatedBy());
        query.setParameter(12, entity.getApprovedBy());
        query.setParameter(13, entity.getApprovedAt());
        query.setParameter(14, entity.getCreatedAt());
        query.setParameter(15, entity.getUpdatedAt());
        query.execute();
        return entity;
    }

    private ClientProfile update(ClientProfile entity) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_client_profile_update");
        registerProfileParams(query, false);

        query.setParameter(1, entity.getClientId());
        query.setParameter(2, entity.getUserId());
        query.setParameter(3, entity.getDateOfBirth());
        query.setParameter(4, entity.getNationalId());
        query.setParameter(5, entity.getAddressLine1());
        query.setParameter(6, entity.getAddressLine2());
        query.setParameter(7, entity.getCity());
        query.setParameter(8, entity.getBranchCode());
        query.setParameter(9, entity.getBranchName());
        query.setParameter(10, entity.getKycStatus().name());
        query.setParameter(11, entity.getCreatedBy());
        query.setParameter(12, entity.getApprovedBy());
        query.setParameter(13, entity.getApprovedAt());
        query.setParameter(14, entity.getCreatedAt());
        query.setParameter(15, entity.getUpdatedAt());
        query.execute();
        return entity;
    }

    private void registerProfileParams(StoredProcedureQuery query, boolean unused) {
        query.registerStoredProcedureParameter(1, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(2, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(3, LocalDate.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(4, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(5, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(6, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(7, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(8, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(9, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(10, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(11, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(12, Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(13, LocalDateTime.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(14, LocalDateTime.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(15, LocalDateTime.class, ParameterMode.IN);
    }
}
