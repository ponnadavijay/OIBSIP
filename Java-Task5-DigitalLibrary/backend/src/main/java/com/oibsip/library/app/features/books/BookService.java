package com.oibsip.library.app.features.books;

import com.oibsip.library.app.shared.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BookService {
    private final BookRepository books;

    public BookService(BookRepository books) {
        this.books = books;
    }

    public void add(BookRequest request) {
        requireFreeIsbn(request.isbn(), 0);
        books.insert(request);
    }

    public void update(long id, BookRequest request) {
        Book book = require(id);
        requireFreeIsbn(request.isbn(), id);
        int onLoan = book.quantity() - book.available();
        if (request.quantity() < onLoan) {
            throw ApiException.conflict(onLoan + " copies are on loan, so the quantity cannot be lower than that");
        }
        books.update(id, request, request.quantity() - onLoan);
    }

    public void delete(long id) {
        Book book = require(id);
        if (book.available() < book.quantity()) {
            throw ApiException.conflict("This book is on loan. Delete it once every copy is back.");
        }
        books.delete(id);
    }

    public Book require(long id) {
        return books.find(id).orElseThrow(() -> ApiException.notFound("Book not found"));
    }

    private void requireFreeIsbn(String isbn, long id) {
        if (books.isbnUsedByOther(isbn, id)) throw ApiException.conflict("Another book already has this ISBN");
    }
}
