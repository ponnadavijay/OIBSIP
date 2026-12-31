package com.oibsip.library.app.features.auth;

import com.oibsip.library.app.features.members.Member;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;
    private final SecurityContextRepository contexts;

    public AuthController(AuthService auth, SecurityContextRepository contexts) {
        this.auth = auth;
        this.contexts = contexts;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@Valid @RequestBody AuthRequests.Register body) {
        auth.register(body);
    }

    @PostMapping("/login")
    public Member login(@Valid @RequestBody AuthRequests.Login body, HttpServletRequest request,
            HttpServletResponse response) {
        Member member = auth.login(body);
        // A fresh session id stops session fixation.
        request.getSession();
        request.changeSessionId();
        return remember(member, request, response);
    }

    /** Keeps the member in the session. Called again whenever their details change. */
    private Member remember(Member member, HttpServletRequest request, HttpServletResponse response) {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                member, null, AuthorityUtils.createAuthorityList("ROLE_" + member.role())));
        contexts.saveContext(context, request, response);
        return member;
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
    }

    @GetMapping("/me")
    public Member me(@AuthenticationPrincipal Member member) {
        return member;
    }

    @PutMapping("/me")
    public Member updateMe(@AuthenticationPrincipal Member member, @Valid @RequestBody AuthRequests.Profile body,
            HttpServletRequest request, HttpServletResponse response) {
        return remember(auth.rename(member, body), request, response);
    }

    @PutMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@AuthenticationPrincipal Member member,
            @Valid @RequestBody AuthRequests.ChangePassword body, HttpServletRequest request,
            HttpServletResponse response) {
        remember(auth.changePassword(member, body), request, response);
    }
}
