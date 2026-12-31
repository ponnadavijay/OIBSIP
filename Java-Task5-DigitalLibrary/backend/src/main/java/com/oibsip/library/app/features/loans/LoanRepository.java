package com.oibsip.library.app.features.loans;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class LoanRepository {
    private static final String SELECT =
            "SELECT l.*, m.name AS member_name FROM loans l JOIN members m ON m.id = l.member_id ";
    private static final String NEWEST_OPEN_FIRST = "ORDER BY l.returned_on IS NOT NULL, l.due_on, l.id DESC";

    private final JdbcClient jdbc;

    public LoanRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<Loan> findAll() {
        return jdbc.sql(SELECT + NEWEST_OPEN_FIRST).query(LoanRepository::map).list();
    }

    public List<Loan> findForMember(long memberId) {
        return jdbc.sql(SELECT + "WHERE l.member_id = ? " + NEWEST_OPEN_FIRST).param(memberId)
                .query(LoanRepository::map).list();
    }

    public Optional<Loan> findOpen(long id, long memberId) {
        return jdbc.sql(SELECT + "WHERE l.id = ? AND l.member_id = ? AND l.returned_on IS NULL").params(id, memberId)
                .query(LoanRepository::map).optional();
    }

    public List<Long> openBookIds(long memberId) {
        return jdbc.sql("SELECT book_id FROM loans WHERE member_id = ? AND returned_on IS NULL").param(memberId)
                .query(Long.class).list();
    }

    public void insert(long bookId, String title, long memberId, LocalDate issued, LocalDate due) {
        jdbc.sql("INSERT INTO loans (book_id, book_title, member_id, issued_on, due_on) VALUES (?, ?, ?, ?, ?)")
                .params(bookId, title, memberId, issued.toString(), due.toString()).update();
    }

    public void close(long id, LocalDate returned, int fine) {
        jdbc.sql("UPDATE loans SET returned_on = ?, fine = ? WHERE id = ?").params(returned.toString(), fine, id).update();
    }

    public boolean markFinePaid(long id) {
        return jdbc.sql("UPDATE loans SET fine_paid = 1 WHERE id = ? AND fine > 0 AND fine_paid = 0").param(id).update() == 1;
    }

    private static Loan map(ResultSet row, int index) throws SQLException {
        long id = row.getLong("book_id");
        Long bookId = row.wasNull() ? null : id;
        String returned = row.getString("returned_on");
        return new Loan(row.getLong("id"), bookId, row.getString("book_title"),
                row.getLong("member_id"), row.getString("member_name"), LocalDate.parse(row.getString("issued_on")),
                LocalDate.parse(row.getString("due_on")), returned == null ? null : LocalDate.parse(returned),
                row.getInt("fine"), row.getBoolean("fine_paid"));
    }
}
