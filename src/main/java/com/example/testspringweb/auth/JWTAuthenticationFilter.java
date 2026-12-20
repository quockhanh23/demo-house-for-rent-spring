package com.example.testspringweb.auth;

import com.example.testspringweb.common.UrlUnCheck;
import com.example.testspringweb.services.UserService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JWTAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";

    private final UserService userService;

    private final JWTService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse,
                                    FilterChain filterChain) throws ServletException, IOException {
        String path = httpServletRequest.getRequestURI();
        List<String> listUrlUncheck = getListUriUncheck();
        if (listUrlUncheck.contains(path)) {
            filterChain.doFilter(httpServletRequest, httpServletResponse);
            return;
        }
        String header = httpServletRequest.getHeader("Authorization");
        if (header != null && header.startsWith(BEARER_PREFIX)
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            String token = header.substring(BEARER_PREFIX.length()).trim();
            if (!token.isEmpty() && !"null".equals(token) && !"undefined".equals(token)) {
                UserDetails userPrinciple;
                try {
                    String username = jwtService.extractUsername(token);
                    userPrinciple = userService.loadUserByUsername(username);
                } catch (JwtException | IllegalArgumentException e) {
                    userPrinciple = null;
                }
                if (userPrinciple == null) {
                    sendUnauthorized(httpServletResponse);
                    return;
                }
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        userPrinciple, null, userPrinciple.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(httpServletRequest));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }
        filterChain.doFilter(httpServletRequest, httpServletResponse);
    }

    private void sendUnauthorized(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"statusCode\":401,\"message\":\"Phiên đăng nhập đã hết hạn, vui lòng đăng nhập lại\"}");
    }

    private List<String> getListUriUncheck() {
        return List.of(UrlUnCheck.URL_HOUSE_LIST,
                UrlUnCheck.URL_HOUSE_LIST_BY_ADDRESS,
                UrlUnCheck.URL_HOUSE_DETAIL,
                UrlUnCheck.GET_ALL_WARD_BY_DISTRICT_AND_COUNT,
                UrlUnCheck.GET_ALL_DISTRICT_AND_COUNT,
                UrlUnCheck.TOP_MOST_EXPENSIVE
                );
    }
}

