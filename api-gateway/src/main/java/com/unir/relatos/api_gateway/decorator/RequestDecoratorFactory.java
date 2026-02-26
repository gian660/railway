package com.unir.relatos.api_gateway.decorator;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.unir.relatos.api_gateway.model.GatewayRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.http.server.reactive.ServerHttpRequestDecorator;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class RequestDecoratorFactory {

    private final ObjectMapper objectMapper;

    private static final java.util.Set<HttpMethod> ALLOWED = java.util.Set.of(
            HttpMethod.GET, HttpMethod.POST, HttpMethod.PUT, HttpMethod.PATCH, HttpMethod.DELETE);

    public ServerHttpRequestDecorator getDecorator(GatewayRequest request) {
        HttpMethod method = request.getTargetMethod();
        if (!ALLOWED.contains(method)) {
            throw new IllegalArgumentException("Invalid http method: " + method);
        }
        return new GatewayRequestDecorator(request, method, objectMapper);
    }
}
