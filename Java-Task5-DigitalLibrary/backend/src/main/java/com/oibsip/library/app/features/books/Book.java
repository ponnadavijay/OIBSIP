package com.oibsip.library.app.features.books;

/** available: copies on the shelf. waiting: members in the advance booking queue. */
public record Book(long id, String title, String author, String isbn, String category, int quantity, int available,
        int waiting) {}
