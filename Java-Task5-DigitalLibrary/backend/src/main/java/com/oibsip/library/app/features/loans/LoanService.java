package com.oibsip.library.app.features.loans;

import com.oibsip.library.app.features.books.Book;
import com.oibsip.library.app.features.books.BookRepository;
import com.oibsip.library.app.features.books.BookService;
import com.oibsip.library.app.features.reservations.ReservationRepository;
import com.oibsip.library.app.shared.ApiException;
import com.oibsip.library.config.LibraryProperties;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LoanService {
    private final LoanRepository loans;
    private final BookService bookService;
    private final BookRepository books;
    private final ReservationRepository reservations;
    private final LibraryProperties rules;
    private final Clock clock;

    public LoanService(LoanRepository loans, BookService bookService, BookRepository books,
            ReservationRepository reservations, LibraryProperties rules, Clock clock) {
        this.loans = loans;
        this.bookService = bookService;
        this.books = books;
        this.reservations = reservations;
        this.rules = rules;
        this.clock = clock;
    }

    public void issue(long bookId, long memberId) {
        Book book = bookService.require(bookId);
        List<Long> open = loans.openBookIds(memberId);
        if (open.contains(bookId)) throw ApiException.conflict("You already have this book");
        if (open.size() >= rules.maxLoans()) {
            throw ApiException.conflict("You can borrow " + rules.maxLoans() + " books at a time. Return one first.");
        }
        if (book.available() == 0) {
            throw ApiException.conflict("Every copy is on loan. You can book it in advance.");
        }
        // Copies on the shelf go to the advance booking queue first.
        if (book.available() <= reservations.countAhead(bookId, memberId)) {
            throw ApiException.conflict("The copies on the shelf are held for members who booked earlier");
        }

        LocalDate today = LocalDate.now(clock);
        books.changeAvailable(bookId, -1);
        loans.insert(bookId, book.title(), memberId, today, today.plusDays(rules.loanDays()));
        reservations.delete(bookId, memberId);
    }

    /** Returns the fine, which is zero when the book is on time. */
    public int giveBack(long loanId, long memberId) {
        Loan loan = loans.findOpen(loanId, memberId)
                .orElseThrow(() -> ApiException.notFound("This loan is not open"));
        int fine = fineToday(loan);
        loans.close(loanId, LocalDate.now(clock), fine);
        books.changeAvailable(loan.bookId(), 1);
        return fine;
    }

    public void markFinePaid(long loanId) {
        if (!loans.markFinePaid(loanId)) throw ApiException.conflict("There is no unpaid fine on this loan");
    }

    @Transactional(readOnly = true)
    public List<Loan> listForMember(long memberId) {
        return withCurrentFines(loans.findForMember(memberId));
    }

    @Transactional(readOnly = true)
    public List<Loan> listAll() {
        return withCurrentFines(loans.findAll());
    }

    private List<Loan> withCurrentFines(List<Loan> list) {
        return list.stream().map(l -> l.returnedOn() == null ? l.withFine(fineToday(l)) : l).toList();
    }

    private int fineToday(Loan loan) {
        long daysLate = ChronoUnit.DAYS.between(loan.dueOn(), LocalDate.now(clock));
        return (int) Math.max(0, daysLate) * rules.finePerDay();
    }
}
