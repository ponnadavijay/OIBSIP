package com.oibsip.library.app.features.reservations;

import com.oibsip.library.app.features.books.Book;
import com.oibsip.library.app.features.books.BookService;
import com.oibsip.library.app.features.loans.LoanRepository;
import com.oibsip.library.app.shared.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ReservationService {
    private final ReservationRepository reservations;
    private final BookService books;
    private final LoanRepository loans;

    public ReservationService(ReservationRepository reservations, BookService books, LoanRepository loans) {
        this.reservations = reservations;
        this.books = books;
        this.loans = loans;
    }

    public void reserve(long bookId, long memberId) {
        Book book = books.require(bookId);
        if (loans.openBookIds(memberId).contains(bookId)) throw ApiException.conflict("You already have this book");
        if (book.available() > book.waiting()) throw ApiException.conflict("A copy is available. You can issue it now.");
        if (!reservations.insert(bookId, memberId)) throw ApiException.conflict("You have already booked this");
    }
}
