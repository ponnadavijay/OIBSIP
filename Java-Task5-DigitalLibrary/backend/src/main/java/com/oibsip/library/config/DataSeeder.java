package com.oibsip.library.config;

import com.oibsip.library.app.features.books.BookRepository;
import com.oibsip.library.app.features.books.BookRequest;
import com.oibsip.library.app.features.members.MemberRepository;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates the admin account and a starter catalogue on the first run. */
@Component
public class DataSeeder implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final MemberRepository members;
    private final BookRepository books;
    private final PasswordEncoder encoder;
    private final LibraryProperties properties;

    public DataSeeder(MemberRepository members, BookRepository books, PasswordEncoder encoder,
            LibraryProperties properties) {
        this.members = members;
        this.books = books;
        this.encoder = encoder;
        this.properties = properties;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (members.hasAdmin()) return;

        String password = properties.adminPassword();
        if (password.isBlank()) {
            password = UUID.randomUUID().toString();
            log.info("Admin account created. Email: {}  Password: {}", properties.adminEmail(), password);
        }
        members.insert("Librarian", properties.adminEmail(), encoder.encode(password), "ADMIN");

        List.of(
                new BookRequest("Clean Code", "Robert C. Martin", "9780132350884", "Computing", 2),
                new BookRequest("Effective Java", "Joshua Bloch", "9780134685991", "Computing", 3),
                new BookRequest("Introduction to Algorithms", "Cormen, Leiserson, Rivest, Stein", "9780262033848", "Computing", 2),
                new BookRequest("Wings of Fire", "A. P. J. Abdul Kalam", "9788173711466", "Biography", 4),
                new BookRequest("The Guide", "R. K. Narayan", "9780143039648", "Fiction", 2),
                new BookRequest("The God of Small Things", "Arundhati Roy", "9780812979657", "Fiction", 1),
                new BookRequest("A Brief History of Time", "Stephen Hawking", "9780553380163", "Science", 2),
                new BookRequest("Sapiens", "Yuval Noah Harari", "9780062316097", "History", 2))
                .forEach(books::insert);
    }
}
