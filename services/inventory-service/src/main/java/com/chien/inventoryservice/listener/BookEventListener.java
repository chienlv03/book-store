package com.chien.inventoryservice.listener;

import com.chien.event.BookEvent;
import com.chien.inventoryservice.model.InventoryItem;
import com.chien.inventoryservice.model.RentalRecord;
import com.chien.inventoryservice.reporitory.InventoryItemRepository;
import com.chien.inventoryservice.reporitory.RentalRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BookEventListener {

    private final InventoryItemRepository itemRepo;
    private final RentalRecordRepository recordRepo;

    @KafkaListener(topics = "${spring.kafka.topic.book-catalog-event}", groupId = "${spring.kafka.consumer.group-id}")
    public void handleBookEvent(BookEvent event) {
        if ("CREATED".equals(event.getAction())) {
            if (!itemRepo.existsByIsbn(event.getIsbn())) {
                InventoryItem item = new InventoryItem();
                item.setIsbn(event.getIsbn());
                item.setTotalQuantity(0); // Khởi tạo số lượng = 0
                item.setAvailableQuantity(0);
                item.setSoldQuantity(0);
                item.setDamagedQuantity(0);
                itemRepo.save(item);

                logAction(event.getIsbn(), "INIT", "Initialize InventoryItem for new ISBN");
            }
        } else if ("DELETED".equals(event.getAction())) {
            itemRepo.findByIsbn(event.getIsbn()).ifPresent(item -> {
                itemRepo.delete(item);
                logAction(event.getIsbn(), "DELETE", "Book deleted from Catalog");
            });
        }
    }

    private void logAction(String isbn, String action, String note) {
        RentalRecord record = new RentalRecord();
        record.setIsbn(isbn);
        record.setCopyId(null);
        record.setUserId("SYSTEM");
        record.setAction(action);
        record.setQuantity(0);
        record.setNote(note);
        recordRepo.save(record);
    }
}
