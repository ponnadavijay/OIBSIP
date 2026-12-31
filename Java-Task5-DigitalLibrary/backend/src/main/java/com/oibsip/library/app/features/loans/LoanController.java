package com.oibsip.library.app.features.loans;

import com.oibsip.library.app.features.members.Member;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LoanController {
    record IssueRequest(@NotNull(message = "Choose a book") Long bookId) {}

    private final LoanService loans;

    public LoanController(LoanService loans) {
        this.loans = loans;
    }

    @GetMapping("/api/loans")
    public List<Loan> mine(@AuthenticationPrincipal Member member) {
        return loans.listForMember(member.id());
    }

    @PostMapping("/api/loans")
    @ResponseStatus(HttpStatus.CREATED)
    public void issue(@AuthenticationPrincipal Member member, @Valid @RequestBody IssueRequest request) {
        loans.issue(request.bookId(), member.id());
    }

    @PostMapping("/api/loans/{id}/return")
    public Map<String, Integer> giveBack(@AuthenticationPrincipal Member member, @PathVariable long id) {
        return Map.of("fine", loans.giveBack(id, member.id()));
    }

    @GetMapping("/api/admin/loans")
    public List<Loan> all() {
        return loans.listAll();
    }

    @PostMapping("/api/admin/loans/{id}/fine-paid")
    public void finePaid(@PathVariable long id) {
        loans.markFinePaid(id);
    }
}
