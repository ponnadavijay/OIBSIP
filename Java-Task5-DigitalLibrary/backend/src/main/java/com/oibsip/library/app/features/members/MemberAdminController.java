package com.oibsip.library.app.features.members;

import com.oibsip.library.app.features.reservations.ReservationRepository;
import com.oibsip.library.app.shared.ApiException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/members")
public class MemberAdminController {
    record ActiveRequest(@NotNull(message = "Say whether the member is active") Boolean active) {}

    private final MemberRepository members;
    private final ReservationRepository reservations;

    public MemberAdminController(MemberRepository members, ReservationRepository reservations) {
        this.members = members;
        this.reservations = reservations;
    }

    @GetMapping
    public List<Member> list() {
        return members.findUsers();
    }

    @PatchMapping("/{id}")
    @Transactional
    public void setActive(@PathVariable long id, @Valid @RequestBody ActiveRequest request) {
        if (!members.setActive(id, request.active())) throw ApiException.notFound("Member not found");
        // A blocked member should not keep other people waiting in a queue.
        if (!request.active()) reservations.deleteForMember(id);
    }
}
