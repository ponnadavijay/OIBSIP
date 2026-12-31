package com.oibsip.library.app.features.auth;

import com.oibsip.library.app.features.members.Member;
import com.oibsip.library.app.features.members.MemberRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/** Ends a session once an admin blocks the member, or the password is changed in another session. */
public class ActiveMemberFilter extends OncePerRequestFilter {
    private final MemberRepository members;

    public ActiveMemberFilter(MemberRepository members) {
        this.members = members;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Member member
                && !isCurrent(member)) {
            request.getSession().invalidate();
            SecurityContextHolder.clearContext();
        }
        chain.doFilter(request, response);
    }

    private boolean isCurrent(Member member) {
        return members.findById(member.id())
                .filter(saved -> saved.active() && saved.passwordHash().equals(member.passwordHash()))
                .isPresent();
    }
}
