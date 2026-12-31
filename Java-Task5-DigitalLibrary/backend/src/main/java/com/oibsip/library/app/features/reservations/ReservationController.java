package com.oibsip.library.app.features.reservations;

import com.oibsip.library.app.features.members.Member;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    private final ReservationService service;
    private final ReservationRepository reservations;

    public ReservationController(ReservationService service, ReservationRepository reservations) {
        this.service = service;
        this.reservations = reservations;
    }

    @GetMapping
    public List<Reservation> mine(@AuthenticationPrincipal Member member) {
        return reservations.findForMember(member.id());
    }

    @PostMapping("/{bookId}")
    @ResponseStatus(HttpStatus.CREATED)
    public void reserve(@AuthenticationPrincipal Member member, @PathVariable long bookId) {
        service.reserve(bookId, member.id());
    }

    @DeleteMapping("/{bookId}")
    public void cancel(@AuthenticationPrincipal Member member, @PathVariable long bookId) {
        reservations.delete(bookId, member.id());
    }
}
