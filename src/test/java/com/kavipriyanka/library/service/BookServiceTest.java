package com.kavipriyanka.library.service;

import com.kavipriyanka.library.dto.BookRequest;
import com.kavipriyanka.library.dto.BookResponse;
import com.kavipriyanka.library.dto.PageResponse;
import com.kavipriyanka.library.entity.Book;
import com.kavipriyanka.library.exception.BadRequestException;
import com.kavipriyanka.library.exception.DuplicateResourceException;
import com.kavipriyanka.library.exception.ResourceNotFoundException;
import com.kavipriyanka.library.repository.BookRepository;
import com.kavipriyanka.library.repository.BorrowRecordRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;
    @Mock
    private BorrowRecordRepository borrowRecordRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    @DisplayName("A new book starts with all copies available")
    void addBook_success() {
        BookRequest request = new BookRequest("Effective Java", "Joshua Bloch", "9780134685991", 2);
        when(bookRepository.existsByIsbn("9780134685991")).thenReturn(false);
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        BookResponse response = bookService.addBook(request);

        assertEquals(2, response.totalCopies());
        assertEquals(2, response.availableCopies());
        assertEquals("Effective Java", response.title());
    }

    @Test
    @DisplayName("Adding a book with an existing ISBN is rejected")
    void addBook_duplicateIsbn() {
        BookRequest request = new BookRequest("Effective Java", "Joshua Bloch", "9780134685991", 2);
        when(bookRepository.existsByIsbn("9780134685991")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> bookService.addBook(request));
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    @DisplayName("Search applies title/author filters with pagination")
    void searchBooks_withFilters() {
        Book book = new Book(1L, "Clean Code", "Robert C. Martin", "9780132350884", 3, 3);
        when(bookRepository.findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCase(
                eq("clean"), eq("martin"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(book)));

        PageResponse<BookResponse> result = bookService.searchBooks("clean", "martin", 0, 5);

        assertEquals(1, result.content().size());
        assertEquals("Clean Code", result.content().get(0).title());

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(bookRepository).findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCase(
                eq("clean"), eq("martin"), captor.capture());
        assertEquals(0, captor.getValue().getPageNumber());
        assertEquals(5, captor.getValue().getPageSize());
    }

    @Test
    @DisplayName("Search with no filters uses empty strings to match all books")
    void searchBooks_noFilters() {
        when(bookRepository.findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCase(
                eq(""), eq(""), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        PageResponse<BookResponse> result = bookService.searchBooks(null, null, 0, 10);

        assertTrue(result.content().isEmpty());
        assertEquals(0, result.totalElements());
    }

    @Test
    @DisplayName("Getting a missing book throws ResourceNotFoundException")
    void getBook_notFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> bookService.getBook(99L));
    }

    @Test
    @DisplayName("Updating total copies keeps borrowed copies consistent")
    void updateBook_adjustsAvailableCopies() {
        // 5 total, 2 available -> 3 borrowed
        Book book = new Book(1L, "Clean Code", "Robert C. Martin", "9780132350884", 5, 2);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        BookResponse response = bookService.updateBook(1L,
                new BookRequest("Clean Code", "Robert C. Martin", "9780132350884", 8));

        assertEquals(8, response.totalCopies());
        assertEquals(5, response.availableCopies());
    }

    @Test
    @DisplayName("Total copies cannot drop below the number of borrowed copies")
    void updateBook_totalCopiesTooLow() {
        Book book = new Book(1L, "Clean Code", "Robert C. Martin", "9780132350884", 5, 2);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        assertThrows(BadRequestException.class, () -> bookService.updateBook(1L,
                new BookRequest("Clean Code", "Robert C. Martin", "9780132350884", 2)));
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    @DisplayName("A book with borrowing history cannot be deleted")
    void deleteBook_withHistory() {
        Book book = new Book(1L, "Clean Code", "Robert C. Martin", "9780132350884", 3, 3);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(borrowRecordRepository.existsByBookId(1L)).thenReturn(true);

        assertThrows(BadRequestException.class, () -> bookService.deleteBook(1L));
        verify(bookRepository, never()).delete(any(Book.class));
    }

    @Test
    @DisplayName("A book without history is deleted")
    void deleteBook_success() {
        Book book = new Book(1L, "Clean Code", "Robert C. Martin", "9780132350884", 3, 3);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(borrowRecordRepository.existsByBookId(1L)).thenReturn(false);

        bookService.deleteBook(1L);

        verify(bookRepository).delete(book);
    }
}
