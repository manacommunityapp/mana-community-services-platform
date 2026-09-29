package com.manacommunity.api.service;

import com.manacommunity.common.enums.*;
import com.manacommunity.api.model.MaintenanceRecord;
import com.manacommunity.api.repository.MaintenanceRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service("inventoryMaintenanceService")
@RequiredArgsConstructor
public class MaintenanceService {

    private final MaintenanceRecordRepository maintenanceRecordRepository;

    public List<MaintenanceRecord> getAllRecords() {
        return maintenanceRecordRepository.findAll();
    }

    public List<MaintenanceRecord> getRecordsByAssetId(Long assetId) {
        return maintenanceRecordRepository.findByAssetIdOrderByMaintenanceDateDesc(assetId);
    }

    @Transactional
    public MaintenanceRecord createRecord(Long assetId, MaintenanceRecord record) {
        record.setAssetId(assetId);
        return maintenanceRecordRepository.save(record);
    }

    @Transactional
    public Optional<MaintenanceRecord> updateRecordStatus(Long id, String status) {
        return maintenanceRecordRepository.findById(id).map(record -> {
            record.setStatus(status);
            return maintenanceRecordRepository.save(record);
        });
    }
}

