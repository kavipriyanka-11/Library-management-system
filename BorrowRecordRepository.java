package com.kavipriyanka.library.repository;

import com.kavipriyanka.library.entity.BorrowRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {

    /** True if the user currently holds an unreturned copy of the book. */
    boolean existsByUserIdAndBookIdAndReturnDateIsNull(Long userId, Long bookId);

    /** True if the book has any borrowing history. */
    boolean existsByBookId(Long bookId);
}
