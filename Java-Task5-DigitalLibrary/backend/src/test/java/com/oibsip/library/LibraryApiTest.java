package com.oibsip.library;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.CookieManager;
import java.net.HttpCookie;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** Drives the running application over HTTP, with real sessions and CSRF tokens. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LibraryApiTest {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final MovableClock CLOCK = new MovableClock();
    private static int counter;

    @LocalServerPort int port;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("LIBRARY_DB", () -> "target/test-" + System.nanoTime() + ".db");
        registry.add("library.admin-password", () -> "admin-pass-1");
    }

    @TestConfiguration
    static class TestClock {
        @Bean
        @Primary
        Clock testClock() {
            return CLOCK;
        }
    }

    static class MovableClock extends Clock {
        Instant now = Instant.parse("2027-01-01T10:00:00Z");

        void addDays(int days) {
            now = now.plusSeconds(days * 86400L);
        }

        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return now; }
    }

    record Reply(int status, JsonNode body) {}

    /** A browser: keeps cookies and sends the CSRF header. */
    class Browser {
        final CookieManager cookies = new CookieManager();
        final HttpClient client = HttpClient.newBuilder().cookieHandler(cookies).build();

        Reply send(String method, String path, Object body) throws Exception {
            String csrf = cookies.getCookieStore().getCookies().stream()
                    .filter(c -> c.getName().equals("XSRF-TOKEN")).map(HttpCookie::getValue).findFirst().orElse("");
            HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                    .header("Content-Type", "application/json").header("X-XSRF-TOKEN", csrf)
                    .method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                            : HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(body)))
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            boolean json = response.headers().firstValue("Content-Type").orElse("").contains("json");
            return new Reply(response.statusCode(), json ? JSON.readTree(response.body()) : null);
        }

        Reply get(String path) throws Exception { return send("GET", path, null); }
        Reply post(String path, Object body) throws Exception { return send("POST", path, body); }

        Reply login(String email, String password) throws Exception {
            get("/api/auth/me");
            return post("/api/auth/login", Map.of("email", email, "password", password));
        }
    }

    private Browser admin;

    @BeforeEach
    void loginAdmin() throws Exception {
        admin = new Browser();
        assertThat(admin.login("admin@library.local", "admin-pass-1").status()).isEqualTo(200);
    }

    private Browser member() throws Exception {
        String email = "member" + ++counter + "@test.dev";
        Browser browser = new Browser();
        browser.get("/api/auth/me");
        Map<String, String> body = Map.of("name", "Member " + counter, "email", email, "password", "password1");
        assertThat(browser.post("/api/auth/register", body).status()).isEqualTo(201);
        assertThat(browser.login(email, "password1").status()).isEqualTo(200);
        return browser;
    }

    private JsonNode book(String title) throws Exception {
        return admin.get("/api/books?search=" + URLEncoder.encode(title, StandardCharsets.UTF_8)).body().get(0);
    }

    private long addBook(String title, int quantity) throws Exception {
        String isbn = String.format("%013d", ++counter);
        Reply reply = admin.post("/api/admin/books", Map.of("title", title, "author", "Author", "isbn", isbn,
                "category", "Test", "quantity", quantity));
        assertThat(reply.status()).isEqualTo(201);
        return book(title).get("id").asLong();
    }

    private static Map<String, Long> loan(long bookId) {
        return Map.of("bookId", bookId);
    }

    @Test
    void accessRules() throws Exception {
        Browser guest = new Browser();
        assertThat(guest.get("/api/books").status()).isEqualTo(401);
        Browser user = member();
        assertThat(user.get("/api/books").status()).isEqualTo(200);
        assertThat(user.get("/api/admin/members").status()).isEqualTo(403);
        assertThat(user.get("/api/auth/me").body().has("passwordHash")).isFalse();
        assertThat(user.post("/api/auth/logout", null).status()).isEqualTo(204);
        assertThat(user.get("/api/auth/me").status()).isEqualTo(401);

        Browser noToken = new Browser();
        assertThat(noToken.post("/api/auth/login", Map.of("email", "a", "password", "b")).status()).isEqualTo(403);
        assertThat(guest.login("admin@library.local", "wrong").status()).isEqualTo(401);
    }

    @Test
    void registrationRejectsDuplicatesAndWeakPasswords() throws Exception {
        Browser browser = new Browser();
        browser.get("/api/auth/me");
        Map<String, String> body = Map.of("name", "A", "email", "ADMIN@library.local", "password", "password1");
        assertThat(browser.post("/api/auth/register", body).status()).isEqualTo(409);
        for (String weak : List.of("short1", "nonumbers")) {
            Map<String, String> bad = Map.of("name", "A", "email", "weak@test.dev", "password", weak);
            assertThat(browser.post("/api/auth/register", bad).status()).isEqualTo(400);
        }
    }

    @Test
    void profileAndPassword() throws Exception {
        Browser user = member();
        String email = user.get("/api/auth/me").body().get("email").asText();
        Browser phone = new Browser();
        phone.login(email, "password1");

        Map<String, String> profile = Map.of("name", " Asha Rao ", "role", "ADMIN");
        assertThat(user.send("PUT", "/api/auth/me", profile).status()).isEqualTo(200);
        JsonNode me = user.get("/api/auth/me").body();
        assertThat(me.get("name").asText()).isEqualTo("Asha Rao");
        assertThat(me.get("role").asText()).isEqualTo("USER");
        assertThat(user.send("PUT", "/api/auth/me", Map.of("name", " ")).status()).isEqualTo(400);

        Map<String, String> wrong = Map.of("currentPassword", "nope", "password", "password2");
        assertThat(user.send("PUT", "/api/auth/password", wrong).status()).isEqualTo(400);
        Map<String, String> right = Map.of("currentPassword", "password1", "password", "password2");
        assertThat(user.send("PUT", "/api/auth/password", right).status()).isEqualTo(204);
        assertThat(user.get("/api/auth/me").status()).isEqualTo(200);
        assertThat(phone.get("/api/auth/me").status()).isEqualTo(401);
        assertThat(new Browser().login(email, "password2").status()).isEqualTo(200);
        assertThat(new Browser().send("PUT", "/api/auth/me", profile).status()).isIn(401, 403);
    }

    @Test
    void searchAndCategories() throws Exception {
        assertThat(admin.get("/api/books?search=NARAYAN").body()).hasSize(1);
        assertThat(admin.get("/api/books?search=%25").body()).isEmpty();
        assertThat(admin.get("/api/books?category=Computing").body()).hasSize(3);
        assertThat(admin.get("/api/books/categories").body().toString()).contains("Fiction");
    }

    @Test
    void issueReturnAndFine() throws Exception {
        long id = addBook("Late Book", 2);
        Browser user = member();
        assertThat(user.post("/api/loans", loan(id)).status()).isEqualTo(201);
        assertThat(user.post("/api/loans", loan(id)).status()).isEqualTo(409);
        assertThat(book("Late Book").get("available").asInt()).isEqualTo(1);

        CLOCK.addDays(17);
        JsonNode open = user.get("/api/loans").body().get(0);
        assertThat(open.get("fine").asInt()).isEqualTo(15);
        String path = "/api/loans/" + open.get("id").asLong() + "/return";
        assertThat(member().post(path, null).status()).isEqualTo(404);
        assertThat(user.post(path, null).body().get("fine").asInt()).isEqualTo(15);
        assertThat(user.post(path, null).status()).isEqualTo(404);
        assertThat(book("Late Book").get("available").asInt()).isEqualTo(2);

        String paid = "/api/admin/loans/" + open.get("id").asLong() + "/fine-paid";
        assertThat(user.post(paid, null).status()).isEqualTo(403);
        assertThat(admin.post(paid, null).status()).isEqualTo(200);
        assertThat(admin.post(paid, null).status()).isEqualTo(409);
    }

    @Test
    void advanceBookingHoldsTheCopyForTheFirstInLine() throws Exception {
        long id = addBook("Popular Book", 1);
        Browser holder = member();
        Browser first = member();
        Browser second = member();
        String reserve = "/api/reservations/" + id;
        assertThat(first.post(reserve, null).status()).isEqualTo(409);
        holder.post("/api/loans", loan(id));
        assertThat(first.post(reserve, null).status()).isEqualTo(201);
        assertThat(first.post(reserve, null).status()).isEqualTo(409);
        assertThat(second.post(reserve, null).status()).isEqualTo(201);

        long loanId = holder.get("/api/loans").body().get(0).get("id").asLong();
        holder.post("/api/loans/" + loanId + "/return", null);
        assertThat(first.get("/api/reservations").body().get(0).get("ready").asBoolean()).isTrue();
        assertThat(second.get("/api/reservations").body().get(0).get("ready").asBoolean()).isFalse();
        assertThat(holder.post("/api/loans", loan(id)).status()).isEqualTo(409);
        assertThat(second.post("/api/loans", loan(id)).status()).isEqualTo(409);
        assertThat(first.post("/api/loans", loan(id)).status()).isEqualTo(201);
        assertThat(first.get("/api/reservations").body()).isEmpty();
    }

    @Test
    void lastCopyGoesToOnePerson() throws Exception {
        long id = addBook("Single Copy", 1);
        List<Browser> users = List.of(member(), member(), member(), member());
        List<Integer> results = IntStream.range(0, 4).parallel().mapToObj(i -> {
            try {
                return users.get(i).post("/api/loans", loan(id)).status();
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        }).sorted().toList();
        assertThat(results).containsExactly(201, 409, 409, 409);
        assertThat(book("Single Copy").get("available").asInt()).isZero();
    }

    @Test
    void loanLimit() throws Exception {
        Browser user = member();
        for (int i = 0; i < 3; i++) {
            assertThat(user.post("/api/loans", loan(addBook("Limit " + i, 1))).status()).isEqualTo(201);
        }
        assertThat(user.post("/api/loans", loan(addBook("Limit 3", 1))).status()).isEqualTo(409);
    }

    @Test
    void adminManagesBooks() throws Exception {
        long id = addBook("Edit Me", 2);
        Browser user = member();
        user.post("/api/loans", loan(id));
        String path = "/api/admin/books/" + id;
        assertThat(admin.send("DELETE", path, null).status()).isEqualTo(409);

        Map<String, Object> edit = Map.of("title", "Edited", "author", "B", "isbn", "123456789X", "category", "C", "quantity", 5);
        assertThat(admin.send("PUT", path, edit).status()).isEqualTo(200);
        assertThat(book("Edited").get("available").asInt()).isEqualTo(4);

        long loanId = user.get("/api/loans").body().get(0).get("id").asLong();
        user.post("/api/loans/" + loanId + "/return", null);
        assertThat(admin.send("DELETE", path, null).status()).isEqualTo(200);
        assertThat(user.get("/api/loans").body().get(0).get("bookTitle").asText()).isEqualTo("Edit Me");
    }

    @Test
    void blockingAMemberEndsTheirSession() throws Exception {
        Browser user = member();
        long id = user.get("/api/auth/me").body().get("id").asLong();
        assertThat(admin.send("PATCH", "/api/admin/members/" + id, Map.of("active", false)).status()).isEqualTo(200);
        assertThat(user.get("/api/loans").status()).isEqualTo(401);
    }

    @Test
    void queriesReachTheAdmin() throws Exception {
        Browser user = member();
        assertThat(user.post("/api/queries", Map.of("subject", "Hours", "message", " ")).status()).isEqualTo(400);
        assertThat(user.post("/api/queries", Map.of("subject", "Hours", "message", "Open on Sunday?")).status()).isEqualTo(201);
        assertThat(admin.get("/api/admin/queries").body().get(0).get("message").asText()).isEqualTo("Open on Sunday?");
    }
}
