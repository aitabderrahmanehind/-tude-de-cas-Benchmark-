package org.example.c_springboot.repositories;

import org.example.c_springboot.entities.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Répertoire pour la gestion des départements dans l'implémentation Spring
 * Boot.
 */
@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {
}
