package com.oibsip.library.app.features.reservations;

import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class ReservationRepository {
    private final JdbcClient jdbc;

    public ReservationRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<Reservation> findForMember(long memberId) {
        return jdbc.sql("""
                SELECT *, available >= position AS ready FROM (
                  SELECT r.id, r.book_id, r.member_id, b.title, b.available,
                         (SELECT COUNT(*) FROM reservations e WHERE e.book_id = r.book_id AND e.id <= r.id) AS position
                  FROM reservations r JOIN books b ON b.id = r.book_id)
                WHERE member_id = ? ORDER BY id""").param(memberId).query((row, i) -> new Reservation(
                        row.getLong("book_id"), row.getString("title"), row.getInt("position"), row.getBoolean("ready")))
                .list();
    }

    /** Members ahead of this one. Someone who is not in the queue is behind everybody. */
    public int countAhead(long bookId, long memberId) {
        return jdbc.sql("""
                SELECT COUNT(*) FROM reservations WHERE book_id = :book AND id < COALESCE(
                  (SELECT id FROM reservations WHERE book_id = :book AND member_id = :member), 9223372036854775807)""")
                .param("book", bookId).param("member", memberId).query(Integer.class).single();
    }

    /** Returns false if the member is already in the queue. */
    public boolean insert(long bookId, long memberId) {
        return jdbc.sql("INSERT INTO reservations (book_id, member_id) VALUES (?, ?) ON CONFLICT DO NOTHING")
                .params(bookId, memberId).update() == 1;
    }

    public void delete(long bookId, long memberId) {
        jdbc.sql("DELETE FROM reservations WHERE book_id = ? AND member_id = ?").params(bookId, memberId).update();
    }

    public void deleteForMember(long memberId) {
        jdbc.sql("DELETE FROM reservations WHERE member_id = ?").param(memberId).update();
    }
}
