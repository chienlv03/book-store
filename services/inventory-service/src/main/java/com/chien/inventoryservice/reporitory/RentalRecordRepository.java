package com.chien.inventoryservice.reporitory;

import com.chien.inventoryservice.model.RentalRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RentalRecordRepository extends JpaRepository<RentalRecord, Long> {
}
