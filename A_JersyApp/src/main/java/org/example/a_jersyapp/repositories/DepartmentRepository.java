package org.example.a_jersyapp.repositories;

import org.example.a_jersyapp.entities.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Répertoire pour la gestion des départements.
 */
@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {
}
