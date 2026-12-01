package com.kavipriyanka.library.dto;

import com.kavipriyanka.library.entity.BorrowRecord;

import java.time.LocalDate;

public record BorrowResponse(Long recordId, Long bookId, String bookTitle, String memberEmail,
                             LocalDate borrowDate, LocalDate dueDate, LocalDate returnDate) {

    public static BorrowResponse from(BorrowRecord record) {
        return new BorrowResponse(
                record.getId(),
                record.getBook().getId(),
                record.getBook().getTitle(),
                record.getUser().getEmail(),
                record.getBorrowDate(),
                record.getDueDate(),
                record.getReturnDate());
    }
}
