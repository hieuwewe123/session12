package org.example.session12.repository;

import org.example.session12.dto.DailyExportStat;
import org.example.session12.dto.TopExportStat;
import org.example.session12.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    @Query(value =
            "SELECT s.id AS supplyId, s.name AS supplyName, SUM(t.amount) AS totalExportQuantity " +
                    "FROM transactions t " +
                    "INNER JOIN supplies s ON t.supply_id = s.id " +
                    "WHERE t.type = 'EXPORT' " +
                    "  AND DATE(t.transaction_date) = CURRENT_DATE " +
                    "GROUP BY s.id, s.name",
            nativeQuery = true)
    List<DailyExportStat> getDailyExportStats();


    @Query("SELECT new org.example.session12.dto.TopExportStat(t.supply.name, SUM(t.amount)) " +
            "FROM Transaction t WHERE t.type = 'EXPORT' " +
            "GROUP BY t.supply.name ORDER BY SUM(t.amount) DESC LIMIT 1")
    Optional<TopExportStat> getTopExportStat();
}