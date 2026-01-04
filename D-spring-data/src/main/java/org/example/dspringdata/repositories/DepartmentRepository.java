package org.example.dspringdata.repositories;

import org.example.dspringdata.entities.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

/**
 * Répertoire Spring Data REST pour la gestion des départements.
 */
@RepositoryRestResource(path = "departments", collectionResourceRel = "departments")
public interface DepartmentRepository extends JpaRepository<Department, Long> {
}
