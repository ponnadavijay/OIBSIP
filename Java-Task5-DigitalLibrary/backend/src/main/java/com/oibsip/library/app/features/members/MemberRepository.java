package com.oibsip.library.app.features.members;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class MemberRepository {
    private final JdbcClient jdbc;

    public MemberRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Member> findByEmail(String email) {
        return jdbc.sql("SELECT * FROM members WHERE email = ?").param(email).query(MemberRepository::map).optional();
    }

    public List<Member> findUsers() {
        return jdbc.sql("SELECT * FROM members WHERE role = 'USER' ORDER BY name").query(MemberRepository::map).list();
    }

    public Optional<Member> findById(long id) {
        return jdbc.sql("SELECT * FROM members WHERE id = ?").param(id).query(MemberRepository::map).optional();
    }

    public boolean hasAdmin() {
        return jdbc.sql("SELECT COUNT(*) FROM members WHERE role = 'ADMIN'").query(Integer.class).single() > 0;
    }

    /** Returns false if the email is already registered. */
    public boolean insert(String name, String email, String passwordHash, String role) {
        return jdbc.sql("""
                INSERT INTO members (name, email, password_hash, role) VALUES (?, ?, ?, ?)
                ON CONFLICT (email) DO NOTHING""")
                .params(name, email, passwordHash, role).update() == 1;
    }

    public void rename(long id, String name) {
        jdbc.sql("UPDATE members SET name = ? WHERE id = ?").params(name, id).update();
    }

    public void setPasswordHash(long id, String passwordHash) {
        jdbc.sql("UPDATE members SET password_hash = ? WHERE id = ?").params(passwordHash, id).update();
    }

    public boolean setActive(long id, boolean active) {
        return jdbc.sql("UPDATE members SET active = ? WHERE id = ? AND role = 'USER'").params(active, id).update() == 1;
    }

    private static Member map(ResultSet row, int index) throws SQLException {
        return new Member(row.getLong("id"), row.getString("name"), row.getString("email"),
                row.getString("password_hash"), row.getString("role"), row.getBoolean("active"));
    }
}
