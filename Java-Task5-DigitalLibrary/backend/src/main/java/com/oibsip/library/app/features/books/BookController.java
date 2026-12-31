package com.oibsip.library.app.features.books;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private final BookRepository books;

    public BookController(BookRepository books) {
        this.books = books;
    }

    @GetMapping
    public List<Book> search(@RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "") String category) {
        return books.search(search.strip(), category);
    }

    @GetMapping("/categories")
    public List<String> categories() {
        return books.categories();
    }
}
