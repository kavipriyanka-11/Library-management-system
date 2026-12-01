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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final BorrowRecordRepository borrowRecordRepository;

    public BookService(BookRepository bookRepository, BorrowRecordRepository borrowRecordRepository) {
        this.bookRepository = bookRepository;
        this.borrowRecordRepository = borrowRecordRepository;
    }

    @Transactional
    public BookResponse addBook(BookRequest request) {
        if (bookRepository.existsByIsbn(request.isbn())) {
            throw new DuplicateResourceException("A book with ISBN " + request.isbn() + " already exists");
        }
        Book book = new Book(null, request.title(), request.author(), request.isbn(),
                request.totalCopies(), request.totalCopies());
        return BookResponse.from(bookRepository.save(book));
    }

    /**
     * Searches books by title and/or author (case-insensitive, partial match) with pagination.
     * When both filters are empty, all books are returned.
     */
    @Transactional(readOnly = true)
    public PageResponse<BookResponse> searchBooks(String title, String author, int page, int size) {
        String titleFilter = title == null ? "" : title.trim();
        String authorFilter = author == null ? "" : author.trim();

        Pageable pageable = PageRequest.of(page, size, Sort.by("title").ascending());
        Page<Book> result = bookRepository
                .findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCase(titleFilter, authorFilter, pageable);

        return PageResponse.from(result, BookResponse::from);
    }

    @Transactional(readOnly = true)
    public BookResponse getBook(Long id) {
        return BookResponse.from(findBook(id));
    }

    @Transactional
    public BookResponse updateBook(Long id, BookRequest request) {
        Book book = findBook(id);

        if (!book.getIsbn().equals(request.isbn()) && bookRepository.existsByIsbn(request.isbn())) {
            throw new DuplicateResourceException("A book with ISBN " + request.isbn() + " already exists");
        }

        // Keep availability consistent with copies that are currently borrowed
        int borrowedCopies = book.getTotalCopies() - book.getAvailableCopies();
        int newAvailable = request.totalCopies() - borrowedCopies;
        if (newAvailable < 0) {
            throw new BadRequestException("Total copies cannot be less than the " + borrowedCopies
                    + " copies currently borrowed");
        }

        book.setTitle(request.title());
        book.setAuthor(request.author());
        book.setIsbn(request.isbn());
        book.setTotalCopies(request.totalCopies());
        book.setAvailableCopies(newAvailable);

        return BookResponse.from(bookRepository.save(book));
    }

    @Transactional
    public void deleteBook(Long id) {
        Book book = findBook(id);
        if (borrowRecordRepository.existsByBookId(id)) {
            throw new BadRequestException("Cannot delete a book that has borrowing history");
        }
        bookRepository.delete(book);
    }

    private Book findBook(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id " + id));
    }
}
