package com.chien.inventoryservice.controller;

import com.chien.inventoryservice.dto.ImportRequest;
import com.chien.inventoryservice.dto.RemoveRequest;
import com.chien.inventoryservice.model.BookCopy;
import com.chien.inventoryservice.service.BookCopyService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/book-copies")
@RequiredArgsConstructor
public class BookCopyController {

    private final BookCopyService copyService;

    @PostMapping("/import-new")
    public ResponseEntity<List<BookCopy>> importNew(
            @RequestBody ImportRequest req,
            @RequestHeader("X-User-Id") String performedBy) {
        return ResponseEntity.ok(copyService.importNewBookCopies(req, performedBy));
    }

    @PostMapping("/remove")
    public ResponseEntity<String> removeCopies(
            @RequestBody RemoveRequest req,
            @RequestHeader("X-User-Id") String performedBy) {
        copyService.removeCopies(req, performedBy);
        return ResponseEntity.ok("Removed " + req.getQuantity() + " copies");
    }

    @GetMapping("/{isbn}")
    public ResponseEntity<Page<BookCopy>> getByIsbn(
            @PathVariable String isbn,
            @PageableDefault(page = 0, size = 10, sort = "id") Pageable pageable
    ) {
        Page<BookCopy> copies = copyService.getCopiesByIsbn(isbn, pageable);
        if (copies.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(copies);
    }
}