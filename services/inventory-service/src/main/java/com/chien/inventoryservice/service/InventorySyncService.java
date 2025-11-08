package com.chien.inventoryservice.service;

import com.chien.inventoryservice.model.InventoryItem;
import com.chien.inventoryservice.model.RentalRecord;
import com.chien.inventoryservice.reporitory.InventoryItemRepository;
import com.chien.inventoryservice.reporitory.RentalRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class InventorySyncService {

    private final InventoryItemRepository itemRepo;
    private final RentalRecordRepository recordRepo;

    // Gọi khi thêm mới sách (import)
    public void syncOnImport(String isbn, int quantity, String performedBy) {
        InventoryItem item = itemRepo.findByIsbn(isbn)
                .orElseGet(() -> createNewItem(isbn));

        item.setTotalQuantity(item.getTotalQuantity() + quantity);
        item.setAvailableQuantity(item.getAvailableQuantity() + quantity);
        itemRepo.save(item);

        logAction(isbn, null, performedBy, "IMPORT", quantity, "Nhập kho");
    }

    // Gọi khi bán sách
    public void syncOnSale(String isbn, String copyId, String customerId) {
        InventoryItem item = itemRepo.findByIsbn(isbn)
                .orElseThrow(() -> new RuntimeException("ISBN not found"));

        if (item.getAvailableQuantity() <= 0) {
            throw new RuntimeException("Out of stock");
        }

        item.setAvailableQuantity(item.getAvailableQuantity() - 1);
        item.setSoldQuantity(item.getSoldQuantity() + 1);
        itemRepo.save(item);

        logAction(isbn, copyId, customerId, "SELL", 1, "Bán sách");
    }

    // Gọi khi hỏng/mất
    public void syncOnDamageOrLost(String isbn, String copyId, String reason, String performedBy) {
        InventoryItem item = itemRepo.findByIsbn(isbn)
                .orElseThrow(() -> new RuntimeException("ISBN not found"));

        if (item.getAvailableQuantity() <= 0) {
            throw new RuntimeException("No available copy to mark as " + reason);
        }

        item.setAvailableQuantity(item.getAvailableQuantity() - 1);
        if ("DAMAGED".equals(reason)) {
            item.setDamagedQuantity(item.getDamagedQuantity() + 1);
        }
        itemRepo.save(item);

        logAction(isbn, copyId, performedBy, reason, 1, reason);
    }

    private InventoryItem createNewItem(String isbn) {
        InventoryItem item = new InventoryItem();
        item.setIsbn(isbn);
        return itemRepo.save(item);
    }

    private void logAction(String isbn, String copyId, String userId, String action, int qty, String note) {
        RentalRecord record = new RentalRecord();
        record.setIsbn(isbn);
        record.setCopyId(copyId);
        record.setUserId(userId);
        record.setAction(action);
        record.setQuantity(qty);
        record.setNote(note);
        recordRepo.save(record);
    }
}
