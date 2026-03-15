package org.example.session12.repository;

import org.example.session12.entity.Supply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface SupplyRepository extends JpaRepository<Supply, Long> {
    Optional<Supply> findByIdAndIsDeletedFalse(Long id);
    List<Supply> findByIsDeletedFalse();

    @Query("SELECT s FROM Supply s WHERE s.isDeleted = false AND LOWER(s.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Supply> searchByName(@Param("name") String name);
}
