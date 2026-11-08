package com.zippy.animal.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zippy.animal.base.ApiResponse;
import com.zippy.animal.constant.SecurityConstants;
import com.zippy.animal.exception.AppException;
import com.zippy.animal.security.*;
import com.zippy.animal.util.BearerTokenUtils;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

@RequiredArgsConstructor
public class AuthAuthenticationFilter extends OncePerRequestFilter {
    private final AuthClient auth;
    private final RestAuthenticationEntryPoint entryPoint;
    private final ObjectMapper mapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader(SecurityConstants.AUTHORIZATION_HEADER);
        String token = BearerTokenUtils.extract(header);
        if (header != null && token == null) {
            entryPoint.commence(request, response, new BadCredentialsException("Invalid bearer token"));
            return;
        }
        if (token != null) {
            try {
                var identity = auth.authenticate(token);
                var authorities = identity.roles().stream().map(SimpleGrantedAuthority::new).toList();
                var context = SecurityContextHolder.createEmptyContext();
                context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(identity.userId(), null, authorities));
                SecurityContextHolder.setContext(context);
            } catch (AppException ex) {
                SecurityContextHolder.clearContext();
                var code = ex.getErrorCode();
                if (code.getStatus().value() == 401) {
                    entryPoint.commence(request, response, new BadCredentialsException("Invalid token"));
                } else {
                    response.setStatus(code.getStatus().value());
                    response.setContentType("application/json");
                    response.setCharacterEncoding("UTF-8");
                    mapper.writeValue(response.getOutputStream(), ApiResponse.error(code.getMessage(), code.name()));
                }
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
