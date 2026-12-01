package com.kavipriyanka.library.service;

import com.kavipriyanka.library.dto.BorrowResponse;
import com.kavipriyanka.library.entity.Book;
import com.kavipriyanka.library.entity.BorrowRecord;
import com.kavipriyanka.library.entity.Role;
import com.kavipriyanka.library.entity.User;
import com.kavipriyanka.library.exception.BadRequestException;
import com.kavipriyanka.library.exception.ResourceNotFoundException;
import com.kavipriyanka.library.repository.BookRepository;
import com.kavipriyanka.library.repository.BorrowRecordRepository;
import com.kavipriyanka.library.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BorrowServiceTest {

    private static final String EMAIL = "member@library.com";

    @Mock
    private BookRepository bookRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private BorrowRecordRepository borrowRecordRepository;

    private BorrowService borrowService;
    private User member;
    private Book book;

    @BeforeEach
    void setUp() {
        borrowService = new BorrowService(bookRepository, userRepository, borrowRecordRepository, 14);
        member = new User(1L, "Member One", EMAIL, "encoded", Role.MEMBER);
        book = new Book(1L, "Clean Code", "Robert C. Martin", "9780132350884", 3, 3);
    }

    @Test
    @DisplayName("Borrowing reduces available copies and sets a 14-day due date")
    void borrowBook_success() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(member));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(borrowRecordRepository.existsByUserIdAndBookIdAndReturnDateIsNull(1L, 1L)).thenReturn(false);
        when(borrowRecordRepository.save(any(BorrowRecord.class))).thenAnswer(inv -> inv.getArgument(0));

        BorrowResponse response = borrowService.borrowBook(1L, EMAIL);

        assertEquals(2, book.getAvailableCopies());
        assertEquals(LocalDate.now(), response.borrowDate());
        assertEquals(LocalDate.now().plusDays(14), response.dueDate());
        assertNull(response.returnDate());
        verify(bookRepository).save(book);
    }

    @Test
    @DisplayName("Borrowing fails when no copies are available")
    void borrowBook_noCopiesAvailable() {
        book.setAvailableCopies(0);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(member));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        assertThrows(BadRequestException.class, () -> borrowService.borrowBook(1L, EMAIL));

        assertEquals(0, book.getAvailableCopies());
        verify(borrowRecordRepository, never()).save(any(BorrowRecord.class));
    }

    @Test
    @DisplayName("Borrowing fails when the member already holds the same book")
    void borrowBook_alreadyBorrowed() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(member));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(borrowRecordRepository.existsByUserIdAndBookIdAndReturnDateIsNull(1L, 1L)).thenReturn(true);

        assertThrows(BadRequestException.class, () -> borrowService.borrowBook(1L, EMAIL));

        assertEquals(3, book.getAvailableCopies());
        verify(borrowRecordRepository, never()).save(any(BorrowRecord.class));
    }

    @Test
    @DisplayName("Borrowing fails when the book does not exist")
    void borrowBook_bookNotFound() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(member));
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> borrowService.borrowBook(99L, EMAIL));
    }

    @Test
    @DisplayName("Returning a book increases available copies and sets the return date")
    void returnBook_success() {
        book.setAvailableCopies(2);
        BorrowRecord record = activeRecord();
        when(borrowRecordRepository.findById(10L)).thenReturn(Optional.of(record));
        when(borrowRecordRepository.save(any(BorrowRecord.class))).thenAnswer(inv -> inv.getArgument(0));

        BorrowResponse response = borrowService.returnBook(10L, EMAIL);

        assertEquals(3, book.getAvailableCopies());
        assertEquals(LocalDate.now(), response.returnDate());
    }

    @Test
    @DisplayName("Returning fails when the book was already returned")
    void returnBook_alreadyReturned() {
        BorrowRecord record = activeRecord();
        record.setReturnDate(LocalDate.now().minusDays(1));
        when(borrowRecordRepository.findById(10L)).thenReturn(Optional.of(record));

        assertThrows(BadRequestException.class, () -> borrowService.returnBook(10L, EMAIL));
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    @DisplayName("A member cannot return a book borrowed by someone else")
    void returnBook_wrongMember() {
        BorrowRecord record = activeRecord();
        when(borrowRecordRepository.findById(10L)).thenReturn(Optional.of(record));

        assertThrows(AccessDeniedException.class, () -> borrowService.returnBook(10L, "other@library.com"));
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    @DisplayName("Returning fails when the borrow record does not exist")
    void returnBook_recordNotFound() {
        when(borrowRecordRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> borrowService.returnBook(404L, EMAIL));
    }

    private BorrowRecord activeRecord() {
        BorrowRecord record = new BorrowRecord();
        record.setId(10L);
        record.setBook(book);
        record.setUser(member);
        record.setBorrowDate(LocalDate.now().minusDays(3));
        record.setDueDate(LocalDate.now().plusDays(11));
        return record;
    }
}
