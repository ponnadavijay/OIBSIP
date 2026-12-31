package com.oibsip.library.app.features.queries;

import java.time.LocalDate;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class QueryRepository {
    private final JdbcClient jdbc;

    public QueryRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<Query> findAll() {
        return jdbc.sql("""
                SELECT q.id, m.name AS member_name, m.email AS member_email, q.subject, q.message, q.created_on
                FROM queries q JOIN members m ON m.id = q.member_id ORDER BY q.id DESC""").query(Query.class).list();
    }

    public void insert(long memberId, String subject, String message, LocalDate date) {
        jdbc.sql("INSERT INTO queries (member_id, subject, message, created_on) VALUES (?, ?, ?, ?)")
                .params(memberId, subject, message, date.toString()).update();
    }
}
