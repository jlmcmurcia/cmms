package com.grash.service;

import com.grash.model.Company;
import com.grash.model.CustomSequence;
import com.grash.repository.CustomSequenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;

@Service
@RequiredArgsConstructor
public class CustomSequenceService {
    private final CustomSequenceRepository customSequenceRepository;
    private final JdbcTemplate jdbcTemplate;

    public CustomSequence findByCompanyId(Long companyId) {
        return customSequenceRepository.findByCompanyId(companyId)
                .orElse(null);
    }

    @Transactional
    public CustomSequence createCustomSequence(Company company) {
        CustomSequence customSequence = new CustomSequence(company);
        return customSequenceRepository.save(customSequence);
    }

    @Transactional
    public CustomSequence getOrCreateCustomSequence(Company company) {
        CustomSequence customSequence = findByCompanyId(company.getId());
        if (customSequence == null) {
            customSequence = createCustomSequence(company);
        }
        return customSequence;
    }

    /**
     * Synergia 2026-12-16: incremento atómico en la base de datos.
     * Antes se leía la entidad, se incrementaba en Java y se guardaba: con varias OTs creadas
     * a la vez (Quartz a las 07:00) se perdían incrementos y se repetían los números WO.
     * Un único UPDATE ... RETURNING no puede devolver el mismo valor a dos llamadas.
     * Devuelve el valor anterior al incremento (misma semántica que getAndIncrement...()).
     */
    private Long next(String column, Company company) {
        String sql = "UPDATE custom_sequence SET " + column + " = " + column + " + 1"
                + " WHERE company_id = ? RETURNING " + column + " - 1";
        try {
            return jdbcTemplate.queryForObject(sql, Long.class, company.getId());
        } catch (EmptyResultDataAccessException e) {
            createCustomSequence(company);
            return jdbcTemplate.queryForObject(sql, Long.class, company.getId());
        }
    }

    public Long getNextWorkOrderSequence(Company company) {
        return next("work_order_sequence", company);
    }

    public Long getNextAssetSequence(Company company) {
        return next("asset_sequence", company);
    }

    public Long getNextPreventiveMaintenanceSequence(Company company) {
        return next("preventive_maintenance_sequence", company);
    }

    public Long getNextLocationSequence(Company company) {
        return next("location_sequence", company);
    }

    public Long getNextRequestSequence(Company company) {
        return next("request_sequence", company);
    }
}
