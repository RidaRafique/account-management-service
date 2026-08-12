package com.company.accountmanagement.repository;

import com.company.accountmanagement.entity.Branch;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.StoredProcedureQuery;

import java.util.List;

@ApplicationScoped
public class BranchRepository {

    @PersistenceContext
    EntityManager em;

    @SuppressWarnings("unchecked")
    public List<Branch> findAll() {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_branch_find_all", Branch.class);
        query.execute();
        return query.getResultList();
    }

    public java.util.Optional<Branch> findByCode(String branchCode) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_branch_find_by_code", Branch.class);
        query.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        query.setParameter(1, branchCode);
        query.execute();
        List<Branch> results = (List<Branch>) query.getResultList();
        return results.stream().findFirst();
    }

    public boolean exists(String branchCode) {
        StoredProcedureQuery query = em.createStoredProcedureQuery("sp_branch_exists");
        query.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter(2, Integer.class, ParameterMode.OUT);
        query.setParameter(1, branchCode);
        query.execute();
        Object result = query.getOutputParameterValue(2);
        return result instanceof Number && ((Number) result).intValue() != 0;
    }
}
