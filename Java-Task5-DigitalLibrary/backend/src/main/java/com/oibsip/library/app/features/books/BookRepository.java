package com.oibsip.library.app.features.books;

import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class BookRepository {
    private static final String SELECT = """
            SELECT b.*, (SELECT COUNT(*) FROM reservations r WHERE r.book_id = b.id) AS waiting FROM books b
            """;

    private final JdbcClient jdbc;

    public BookRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Empty filters match everything. instr() treats % and _ as normal letters. */
    public List<Book> search(String text, String category) {
        return jdbc.sql(SELECT + """
                WHERE (instr(lower(b.title), lower(:text)) > 0 OR instr(lower(b.author), lower(:text)) > 0 OR :text = '')
                  AND (:category = '' OR b.category = :category)
                ORDER BY b.title""")
                .param("text", text).param("category", category).query(Book.class).list();
    }

    public Optional<Book> find(long id) {
        return jdbc.sql(SELECT + "WHERE b.id = ?").param(id).query(Book.class).optional();
    }

    public List<String> categories() {
        return jdbc.sql("SELECT DISTINCT category FROM books ORDER BY category").query(String.class).list();
    }

    public boolean isbnUsedByOther(String isbn, long id) {
        return jdbc.sql("SELECT COUNT(*) FROM books WHERE isbn = ? AND id <> ?").params(isbn, id)
                .query(Integer.class).single() > 0;
    }

    public void insert(BookRequest b) {
        jdbc.sql("INSERT INTO books (title, author, isbn, category, quantity, available) VALUES (?, ?, ?, ?, ?, ?)")
                .params(b.title().strip(), b.author().strip(), b.isbn(), b.category().strip(), b.quantity(), b.quantity())
                .update();
    }

    public void update(long id, BookRequest b, int available) {
        jdbc.sql("UPDATE books SET title = ?, author = ?, isbn = ?, category = ?, quantity = ?, available = ? WHERE id = ?")
                .params(b.title().strip(), b.author().strip(), b.isbn(), b.category().strip(), b.quantity(), available, id)
                .update();
    }

    public void changeAvailable(long id, int change) {
        jdbc.sql("UPDATE books SET available = available + ? WHERE id = ?").params(change, id).update();
    }

    public void delete(long id) {
        jdbc.sql("DELETE FROM books WHERE id = ?").param(id).update();
    }
}
