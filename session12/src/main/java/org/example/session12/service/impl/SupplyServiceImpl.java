package org.example.session12.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.session12.dto.DailyExportStat;
import org.example.session12.dto.TopExportStat;
import org.example.session12.entity.Supply;
import org.example.session12.entity.Transaction;
import org.example.session12.entity.TransactionType;
import org.example.session12.exception.ResourceNotFoundException;
import org.example.session12.repository.SupplyRepository;
import org.example.session12.repository.TransactionRepository;
import org.example.session12.service.SupplyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class SupplyServiceImpl implements SupplyService {

    private final SupplyRepository supplyRepository;
    private final TransactionRepository transactionRepository;

    // Logger riêng cho history.log
    private static final Logger historyLogger = LoggerFactory.getLogger("HISTORY_LOG");

    @Override
    @Transactional
    public Supply create(Supply supply) {
        if (supply.getName() == null || supply.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Tên vật tư không được để trống");
        }
        supply.setQuantity(0);
        supply.setIsDeleted(false);
        Supply saved = supplyRepository.save(supply);
        log.info("Đã tạo mới vật tư: {} với ID: {}", saved.getName(), saved.getId());
        return saved;
    }

    @Override
    @Transactional
    public Supply update(Long id, Supply updateData) {
        if (updateData.getId() != null || updateData.getQuantity() != null) {
            log.warn("Client cố tình gửi dữ liệu cấm (id hoặc quantity) cho ID: {}", id);
            throw new IllegalArgumentException("Không được cập nhật trường id hoặc quantity");
        }

        Supply existing = supplyRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vật tư ID " + id + " không tồn tại hoặc đã bị xóa"));

        if (updateData.getName() != null) existing.setName(updateData.getName());
        if (updateData.getSpecification() != null) existing.setSpecification(updateData.getSpecification());
        if (updateData.getProvider() != null) existing.setProvider(updateData.getProvider());

        return supplyRepository.save(existing);
    }

    @Override
    @Transactional
    public void softDelete(Long id) {
        Supply supply = supplyRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vật tư ID " + id + " không tồn tại hoặc đã bị xóa"));
        supply.setIsDeleted(true);
        supplyRepository.save(supply);
    }

    @Override
    public List<Supply> getAllActive() {
        List<Supply> list = supplyRepository.findByIsDeletedFalse();
        log.debug("Đã truy vấn {} bản ghi vật tư đang hoạt động từ Database", list.size());
        return list;
    }

    @Override
    public List<Supply> searchByName(String name) {
        List<Supply> list = supplyRepository.searchByName(name);
        if (list.isEmpty()) {
            log.info("Không tìm thấy vật tư nào khớp với từ khóa: {}", name);
        }
        return list;
    }

    @Override
    @Transactional
    public void export(Long id, Integer amount) {
        Supply supply = supplyRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vật tư ID " + id + " không tồn tại hoặc đã bị xóa"));

        if (supply.getQuantity() < amount) {
            log.error("Thất bại khi xuất kho ID {}: Yêu cầu {}, hiện có {}", id, amount, supply.getQuantity());
            throw new IllegalArgumentException("Số lượng tồn kho không đủ để xuất");
        }

        int oldQuantity = supply.getQuantity();
        supply.setQuantity(oldQuantity - amount);
        supplyRepository.save(supply);

        Transaction trans = Transaction.builder()
                .supply(supply)
                .type(TransactionType.EXPORT)
                .amount(amount)
                .build();
        transactionRepository.save(trans);
    }

    @Override
    @Transactional
    public void importSupply(Long id, Integer amount) {
        Supply supply = supplyRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vật tư ID " + id + " không tồn tại hoặc đã bị xóa"));

        int oldQuantity = supply.getQuantity();
        supply.setQuantity(oldQuantity + amount);
        supplyRepository.save(supply);

        Transaction trans = Transaction.builder()
                .supply(supply)
                .type(TransactionType.IMPORT)
                .amount(amount)
                .build();
        transactionRepository.save(trans);

        historyLogger.info("Nhập kho ID {}, số lượng +{}, tồn cũ {}", id, amount, oldQuantity);
    }

    @Override
    public List<DailyExportStat> getDailyExportStatistics() {
        log.info("Bắt đầu chạy thống kê xuất kho trong ngày...");
        long start = System.currentTimeMillis();

        List<DailyExportStat> stats = transactionRepository.getDailyExportStats();

        long duration = System.currentTimeMillis() - start;
        log.info("Hoàn thành thống kê xuất kho trong ngày (thời gian: {} ms)", duration);
        return stats;
    }
    @Override
    public TopExportStat getTopExportSupply() {
        Optional<TopExportStat> topOpt = transactionRepository.getTopExportStat();
        if (topOpt.isEmpty()) {
            throw new ResourceNotFoundException("Chưa có dữ liệu giao dịch để thống kê");
        }
        return topOpt.get();
    }
}
