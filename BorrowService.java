package com.kavipriyanka.library.service;

import com.kavipriyanka.library.dto.BorrowResponse;
import com.kavipriyanka.library.entity.Book;
import com.kavipriyanka.library.entity.BorrowRecord;
import com.kavipriyanka.library.entity.User;
import com.kavipriyanka.library.exception.BadRequestException;
import com.kavipriyanka.library.exception.ResourceNotFoundException;
import com.kavipriyanka.library.repository.BookRepository;
import com.kavipriyanka.library.repository.BorrowRecordRepository;
import com.kavipriyanka.library.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class BorrowService {

    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final BorrowRecordRepository borrowRecordRepository;
    private final int borrowDays;

    public BorrowService(BookRepository bookRepository,
                         UserRepository userRepository,
                         BorrowRecordRepository borrowRecordRepository,
                         @Value("${app.library.borrow-days:14}") int borrowDays) {
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.borrowRecordRepository = borrowRecordRepository;
        this.borrowDays = borrowDays;
    }

    /**
     * Borrows a book for the given member: reduces the available copies by one
     * and sets a due date {@code borrowDays} (14 by default) from today.
     */
    @Transactional
    public BorrowResponse borrowBook(Long bookId, String memberEmail) {
        User user = userRepository.findByEmail(memberEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + memberEmail));
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id " + bookId));

        if (book.getAvailableCopies() <= 0) {
            throw new BadRequestException("No copies of '" + book.getTitle() + "' are currently available");
        }
        if (borrowRecordRepository.existsByUserIdAndBookIdAndReturnDateIsNull(user.getId(), bookId)) {
            throw new BadRequestException("You have already borrowed '" + book.getTitle() + "' and not returned it");
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

        BorrowRecord record = new BorrowRecord();
        record.setBook(book);
        record.setUser(user);
        record.setBorrowDate(LocalDate.now());
        record.setDueDate(LocalDate.now().plusDays(borrowDays));

        return BorrowResponse.from(borrowRecordRepository.save(record));
    }

    /**
     * Returns a borrowed book: marks the record as returned and increases the available copies by one.
     */
    @Transactional
    public BorrowResponse returnBook(Long recordId, String memberEmail) {
        BorrowRecord record = borrowRecordRepository.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Borrow record not found with id " + recordId));

        if (!record.getUser().getEmail().equals(memberEmail)) {
            throw new AccessDeniedException("You can only return books that you borrowed");
        }
        if (record.getReturnDate() != null) {
            throw new BadRequestException("This book has already been returned");
        }

        record.setReturnDate(LocalDate.now());

        Book book = record.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);

        return BorrowResponse.from(borrowRecordRepository.save(record));
    }
}
