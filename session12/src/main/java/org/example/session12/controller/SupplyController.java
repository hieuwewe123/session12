package org.example.session12.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.session12.dto.AmountDto;
import org.example.session12.dto.DailyExportStat;
import org.example.session12.dto.TopExportStat;
import org.example.session12.entity.Supply;
import org.example.session12.response.ApiResponse;
import org.example.session12.service.SupplyService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/supplies")
@RequiredArgsConstructor
@Slf4j
public class SupplyController {

    private final SupplyService supplyService;

    // Chức năng 1: Thêm mới
    @PostMapping
    public ResponseEntity<ApiResponse<Supply>> create(@RequestBody Supply supply) {
        Supply saved = supplyService.create(supply);
        return ResponseEntity.status(201)
                .body(ApiResponse.created(saved, "Tạo mới vật tư thành công"));
    }

    // Chức năng 2: Cập nhật
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Supply>> update(@PathVariable Long id, @RequestBody Supply updateData) {
        Supply updated = supplyService.update(id, updateData);
        return ResponseEntity.ok(ApiResponse.success(updated, "Cập nhật vật tư thành công"));
    }

    // Chức năng 3: Xóa mềm
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> softDelete(@PathVariable Long id) {
        supplyService.softDelete(id);
        return ResponseEntity.noContent().build();
    }

    // Chức năng 4: Danh sách
    @GetMapping
    public ResponseEntity<ApiResponse<List<Supply>>> getAll() {
        List<Supply> list = supplyService.getAllActive();
        return ResponseEntity.ok(ApiResponse.success(list, "Lấy danh sách vật tư thành công"));
    }

    // Chức năng 5: Tìm kiếm theo tên
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Supply>>> search(@RequestParam String name) {
        List<Supply> list = supplyService.searchByName(name);
        return ResponseEntity.ok(ApiResponse.success(list, "Kết quả tìm kiếm"));
    }

    // Chức năng 6: Xuất kho
    @PatchMapping("/{id}/export")
    public ResponseEntity<ApiResponse<String>> export(@PathVariable Long id, @RequestBody AmountDto dto) {
        supplyService.export(id, dto.getAmount());
        return ResponseEntity.ok(ApiResponse.success(null, "Xuất kho thành công"));
    }

    // Chức năng 7: Nhập kho
    @PatchMapping("/{id}/import")
    public ResponseEntity<ApiResponse<String>> importSupply(@PathVariable Long id, @RequestBody AmountDto dto) {
        supplyService.importSupply(id, dto.getAmount());
        return ResponseEntity.ok(ApiResponse.success(null, "Nhập kho thành công"));
    }

    // Chức năng 8: Thống kê xuất kho hôm nay
    @GetMapping("/statistics/daily-export")
    public ResponseEntity<ApiResponse<List<DailyExportStat>>> dailyExport() {
        List<DailyExportStat> stats = supplyService.getDailyExportStatistics();
        return ResponseEntity.ok(ApiResponse.success(stats, "Thống kê xuất kho trong ngày"));
    }

    // Chức năng 9: Thống kê vật tư xuất nhiều nhất
    @GetMapping("/statistics/top-export")
    public ResponseEntity<ApiResponse<TopExportStat>> topExport() {
        TopExportStat top = supplyService.getTopExportSupply();
        return ResponseEntity.ok(ApiResponse.success(top, "Vật tư xuất kho nhiều nhất"));
    }
}
