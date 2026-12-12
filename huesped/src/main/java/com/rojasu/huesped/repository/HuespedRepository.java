package com.rojasu.huesped.repository;

import com.rojasu.huesped.entity.Huesped;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HuespedRepository extends JpaRepository<Huesped, Long> {

    boolean existsByDni(String dni);

    Optional<Huesped> findByDni(String dni);
}
