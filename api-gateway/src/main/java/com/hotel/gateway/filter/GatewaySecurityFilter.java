package com.hotel.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Global security filter for API Gateway.
 *
 * Responsibilities:
 * - Request logging with trace ID
 * - JWT token validation (basic check)
 * - Request/Response correlation tracking
 */
@Component
@Slf4j
public class GatewaySecurityFilter implements GlobalFilter {

    private static final String TRACE_ID_HEADER = "X-Trace-Id";
    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String traceId = UUID.randomUUID().toString();
        String path = exchange.getRequest().getPath().toString();
        String method = exchange.getRequest().getMethod().toString();

        // Add trace ID to headers
        exchange.getRequest().mutate()
                .header(TRACE_ID_HEADER, traceId)
                .build();

        // Log incoming request
        log.info("[{}] {} {} from {}",
                traceId,
                method,
                path,
                exchange.getRequest().getRemoteAddress()
        );

        // Check if protected endpoint requires JWT
        if (isProtectedEndpoint(path)) {
            String authHeader = exchange.getRequest().getHeaders().getFirst(AUTHORIZATION_HEADER);

            if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
                log.warn("[{}] Missing or invalid authorization header for protected endpoint: {}",
                        traceId, path);
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }

            String token = authHeader.substring(BEARER_PREFIX.length());
            log.debug("[{}] Token received for authentication", traceId);
        }

        return chain.filter(exchange)
                .doFinally(signalType -> {
                    int statusCode = exchange.getResponse().getStatusCode() != null
                            ? exchange.getResponse().getStatusCode().value()
                            : 500;
                    log.info("[{}] {} {} - {}",
                            traceId,
                            method,
                            path,
                            statusCode
                    );
                });
    }

    /**
     * Check if endpoint requires JWT authentication.
     *
     * @param path the request path
     * @return true if endpoint is protected
     */
    private boolean isProtectedEndpoint(String path) {
        // Public endpoints
        if (path.startsWith("/auth/login") ||
                path.startsWith("/auth/register") ||
                path.startsWith("/actuator") ||
                path.startsWith("/swagger") ||
                path.startsWith("/v3/api-docs")) {
            return false;
        }
        // All other endpoints require authentication
        return path.startsWith("/api/");
    }
}