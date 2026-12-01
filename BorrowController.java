package com.kavipriyanka.library.controller;

import com.kavipriyanka.library.dto.BorrowResponse;
import com.kavipriyanka.library.service.BorrowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api")
@Tag(name = "Borrowing", description = "Borrow and return books (MEMBER)")
public class BorrowController {

    private final BorrowService borrowService;

    public BorrowController(BorrowService borrowService) {
        this.borrowService = borrowService;
    }

    @Operation(summary = "Borrow a book (MEMBER) - due in 14 days")
    @PostMapping("/borrow/{bookId}")
    public ResponseEntity<BorrowResponse> borrowBook(@PathVariable Long bookId, Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(borrowService.borrowBook(bookId, principal.getName()));
    }

    @Operation(summary = "Return a borrowed book (MEMBER)")
    @PostMapping("/return/{recordId}")
    public ResponseEntity<BorrowResponse> returnBook(@PathVariable Long recordId, Principal principal) {
        return ResponseEntity.ok(borrowService.returnBook(recordId, principal.getName()));
    }
}
