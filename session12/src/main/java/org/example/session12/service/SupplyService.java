package org.example.session12.service;

import org.example.session12.dto.DailyExportStat;
import org.example.session12.dto.TopExportStat;
import org.example.session12.entity.Supply;

import java.util.List;
import java.util.Optional;

public interface SupplyService {
    Supply create(Supply supply);
    Supply update(Long id, Supply updateData);
    void softDelete(Long id);
    List<Supply> getAllActive();
    List<Supply> searchByName(String name);
    void export(Long id, Integer amount);
    void importSupply(Long id, Integer amount);
    List<DailyExportStat> getDailyExportStatistics();
    TopExportStat getTopExportSupply();
}
