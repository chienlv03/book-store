package com.chien.inventoryservice.reporitory;

import com.chien.inventoryservice.model.BookCopy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookCopyRepository extends JpaRepository<BookCopy, Long> {
    List<BookCopy> findByIsbnAndStatus(String isbn, BookCopy.CopyStatus status);
    Optional<BookCopy> findTopByIsbnOrderByCopyIdDesc(String isbn);

    Page<BookCopy> findByIsbn(String isbn, Pageable pageable);
}
