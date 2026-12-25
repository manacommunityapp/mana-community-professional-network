package com.cpn.infrastructure.multitenancy;

import com.cpn.infrastructure.security.CustomUserDetails;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class TenantFilter extends OncePerRequestFilter {

    private static final String TENANT_HEADER = "X-Tenant-ID";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String headerTenant = request.getHeader(TENANT_HEADER);

        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof CustomUserDetails user) {
            boolean isSuperAdmin = user.getAuthorities().stream()
                    .anyMatch(a -> "ROLE_SUPER_ADMIN".equals(a.getAuthority()));
            String userTenant = user.getTenantId() != null ? user.getTenantId().toString() : null;
            if (StringUtils.hasText(headerTenant) && !isSuperAdmin
                    && (userTenant == null || !headerTenant.equals(userTenant))) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Cross-tenant header rejected");
                return;
            }
            String effectiveTenant = (isSuperAdmin && StringUtils.hasText(headerTenant))
                    ? headerTenant
                    : userTenant;
            if (StringUtils.hasText(effectiveTenant)) {
                TenantContext.setTenantId(effectiveTenant);
            }
        }

        try {
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }
}
