package com.oibsip.library.app.features.queries;

import com.oibsip.library.app.features.members.Member;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class QueryController {
    record QueryRequest(
            @NotBlank(message = "Enter a subject") @Size(max = 120, message = "Subject is too long") String subject,
            @NotBlank(message = "Enter a message") @Size(max = 2000, message = "Message is too long") String message) {}

    private final QueryRepository queries;
    private final Clock clock;

    public QueryController(QueryRepository queries, Clock clock) {
        this.queries = queries;
        this.clock = clock;
    }

    @PostMapping("/api/queries")
    @ResponseStatus(HttpStatus.CREATED)
    public void send(@AuthenticationPrincipal Member member, @Valid @RequestBody QueryRequest request) {
        queries.insert(member.id(), request.subject().strip(), request.message().strip(), LocalDate.now(clock));
    }

    @GetMapping("/api/admin/queries")
    public List<Query> all() {
        return queries.findAll();
    }
}
