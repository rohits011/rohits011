package com.careerforge.shared.security;

import java.time.Instant;
import org.springframework.core.MethodParameter;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

@Component
public class CurrentUserArgumentResolver implements HandlerMethodArgumentResolver {
    private final UserDirectory users;

    public CurrentUserArgumentResolver(UserDirectory users) {
        this.users = users;
    }

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.getParameterType().equals(CurrentUser.class);
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mav, NativeWebRequest request,
            WebDataBinderFactory binderFactory) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (!(auth instanceof JwtAuthenticationToken token)) {
            throw new IllegalStateException("No JWT authentication present");
        }
        return fromJwt(token.getToken(), users);
    }

    public static CurrentUser fromJwt(Jwt jwt, UserDirectory users) {
        String uid = jwt.getSubject();
        String email = jwt.getClaimAsString("email");
        Boolean verified = jwt.getClaim("email_verified");
        Object at = jwt.getClaim("auth_time");
        Instant authTime = at instanceof Number n ? Instant.ofEpochSecond(n.longValue())
                : at instanceof Instant i ? i : null;
        var id = users.provision(uid, email, jwt.getClaimAsString("name"));
        return new CurrentUser(id, uid, email, Boolean.TRUE.equals(verified), authTime);
    }
}
