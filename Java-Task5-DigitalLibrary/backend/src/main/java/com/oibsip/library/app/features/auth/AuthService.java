package com.oibsip.library.app.features.auth;

import com.oibsip.library.app.features.members.Member;
import com.oibsip.library.app.features.members.MemberRepository;
import com.oibsip.library.app.shared.ApiException;
import java.util.Locale;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final MemberRepository members;
    private final PasswordEncoder encoder;
    private final String dummyHash;

    public AuthService(MemberRepository members, PasswordEncoder encoder) {
        this.members = members;
        this.encoder = encoder;
        this.dummyHash = encoder.encode("no-such-account");
    }

    public void register(AuthRequests.Register request) {
        boolean added = members.insert(request.name().strip(), normalise(request.email()),
                encoder.encode(request.password()), "USER");
        if (!added) throw ApiException.conflict("An account with this email already exists");
    }

    public Member login(AuthRequests.Login request) {
        Optional<Member> member = members.findByEmail(normalise(request.email()));
        // Always check a hash, so unknown emails take as long as known ones.
        boolean matches = encoder.matches(request.password(), member.map(Member::passwordHash).orElse(dummyHash));
        if (member.isEmpty() || !matches) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Email or password is incorrect");
        }
        if (!member.get().active()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This account is blocked. Please contact the library.");
        }
        return member.get();
    }

    public Member rename(Member member, AuthRequests.Profile request) {
        members.rename(member.id(), request.name().strip());
        return members.findById(member.id()).orElseThrow();
    }

    public Member changePassword(Member member, AuthRequests.ChangePassword request) {
        if (!encoder.matches(request.currentPassword(), member.passwordHash())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Your current password is incorrect");
        }
        members.setPasswordHash(member.id(), encoder.encode(request.password()));
        return members.findById(member.id()).orElseThrow();
    }

    private static String normalise(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
