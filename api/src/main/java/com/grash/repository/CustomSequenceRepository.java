package com.grash.repository;

import com.grash.model.CustomSequence;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomSequenceRepository extends JpaRepository<CustomSequence, Long> {
    // Bloqueo de fila (SELECT ... FOR UPDATE): evita que dos OTs creadas a la vez
    // lean el mismo contador y reciban el mismo número WO.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<CustomSequence> findByCompanyId(Long companyId);
}
