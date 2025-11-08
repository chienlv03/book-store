package com.chien.inventoryservice.service;

import com.chien.inventoryservice.dto.ImportRequest;
import com.chien.inventoryservice.dto.RemoveRequest;
import com.chien.inventoryservice.model.BookCopy;
import com.chien.inventoryservice.model.InventoryItem;
import com.chien.inventoryservice.model.RentalRecord;
import com.chien.inventoryservice.reporitory.BookCopyRepository;
import com.chien.inventoryservice.reporitory.InventoryItemRepository;
import com.chien.inventoryservice.reporitory.RentalRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class BookCopyService {

    private final BookCopyRepository copyRepo;
    private final InventoryItemRepository itemRepo;
    private final RentalRecordRepository recordRepo;

    // === THÊM SÁCH MỚI ===
    public List<BookCopy> importNewBookCopies(ImportRequest req, String performedBy) {
        String isbn = req.getIsbn();
        int quantity = req.getQuantity();
        String location = req.getLocation();
        if (!itemRepo.existsByIsbn(isbn)) {
            throw new RuntimeException("ISBN already has copies. Use add-existing.");
        }

        // Tạo InventoryItem đã được Kafka làm trước → chỉ cần cập nhật số lượng
        InventoryItem item = itemRepo.findByIsbn(isbn)
                .orElseThrow(() -> new RuntimeException("InventoryItem not found. Ensure Catalog sent CREATED event."));
        item.setTotalQuantity(item.getTotalQuantity() + quantity);
        item.setAvailableQuantity(item.getAvailableQuantity() + quantity);
        itemRepo.save(item);

        // Tạo BookCopy
        int nextSeq = getNextSequence(isbn);
        List<BookCopy> copies = createCopies(isbn, quantity, location, nextSeq);

        // Log
        logAction(isbn, null, performedBy, "IMPORT", quantity, "Nhập sách mới");

        return copies;
    }

    // === BỚT SỐ LƯỢNG ===
    public void removeCopies(RemoveRequest req, String performedBy) {
        String isbn = req.getIsbn();
        int quantity = req.getQuantity();
        String reason = req.getReason().toUpperCase();

        if (!"DAMAGED".equals(reason) && !"LOST".equals(reason)) {
            throw new RuntimeException("Reason must be DAMAGED or LOST");
        }

        InventoryItem item = itemRepo.findByIsbn(isbn)
                .orElseThrow(() -> new RuntimeException("ISBN not found"));

        List<BookCopy> available = copyRepo.findByIsbnAndStatus(isbn, BookCopy.CopyStatus.AVAILABLE);
        if (available.size() < quantity) {
            throw new RuntimeException("Not enough available copies");
        }

        // Cập nhật BookCopy
        for (int i = 0; i < quantity; i++) {
            BookCopy copy = available.get(i);
            copy.setStatus("DAMAGED".equals(reason) ? BookCopy.CopyStatus.DAMAGED : BookCopy.CopyStatus.LOST);
            copyRepo.save(copy);

            // Log mỗi copy
            logAction(isbn, copy.getCopyId(), performedBy, reason, 1, reason);
        }

        // Cập nhật InventoryItem
        item.setAvailableQuantity(item.getAvailableQuantity() - quantity);
        if ("DAMAGED".equals(reason)) {
            item.setDamagedQuantity(item.getDamagedQuantity() + quantity);
        } else {
            item.setTotalQuantity(item.getTotalQuantity() - quantity); // LOST giảm total
        }
        itemRepo.save(item);
    }

    public Page<BookCopy> getCopiesByIsbn(String isbn, Pageable pageable) {
        return copyRepo.findByIsbn(isbn, pageable);
    }

    private List<BookCopy> createCopies(String isbn, int quantity, String location, int startSeq) {
        List<BookCopy> copies = new ArrayList<>();
        for (int i = 0; i < quantity; i++) {
            BookCopy copy = new BookCopy();
            copy.setIsbn(isbn);
            copy.setCopyId(generateCopyId(isbn, startSeq + i));
            copy.setBarcode(generateBarcode());
            copy.setLocation(location);
            copy.setStatus(BookCopy.CopyStatus.AVAILABLE);
            copies.add(copyRepo.save(copy));
        }
        return copies;
    }

    private int getNextSequence(String isbn) {
        return copyRepo.findTopByIsbnOrderByCopyIdDesc(isbn)
                .map(copy -> extractSeq(copy.getCopyId()))
                .orElse(0) + 1;
    }

    private int extractSeq(String copyId) {
        try {
            return Integer.parseInt(copyId.substring(copyId.lastIndexOf("-") + 1));
        } catch (Exception e) {
            return 0;
        }
    }

    private String generateCopyId(String isbn, int seq) {
        String cleanIsbn = isbn.replaceAll("[^0-9]", "").substring(0, Math.min(6, isbn.length()));
        return "BC-" + cleanIsbn + "-" + String.format("%03d", seq);
    }

    private String generateBarcode() {
        return "89350469" + System.nanoTime() % 100000;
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
