package com.oibsip.library.app.features.loans;

import java.time.LocalDate;

/** For a book that is still out, fine is what it would be if returned today. */
public record Loan(long id, Long bookId, String bookTitle, long memberId, String memberName, LocalDate issuedOn,
        LocalDate dueOn, LocalDate returnedOn, int fine, boolean finePaid) {
    Loan withFine(int amount) {
        return new Loan(id, bookId, bookTitle, memberId, memberName, issuedOn, dueOn, returnedOn, amount, finePaid);
    }
}
