package com.unir.relatos.api_gateway.filter;

import com.unir.relatos.api_gateway.decorator.RequestDecoratorFactory;
import com.unir.relatos.api_gateway.model.GatewayRequest;
import com.unir.relatos.api_gateway.utils.RequestBodyExtractor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;


@Component
@RequiredArgsConstructor
@Slf4j
public class RequestTranslationFilter implements GlobalFilter {

    private final RequestBodyExtractor requestBodyExtractor;
    private final RequestDecoratorFactory requestDecoratorFactory;
    private static final String GATEWAY_HEADER = "X-Gateway-Request";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        if (!exchange.getRequest().getMethod().equals(HttpMethod.POST)) {
            return chain.filter(exchange);
        }

        String gatewayHeader = exchange.getRequest().getHeaders().getFirst(GATEWAY_HEADER);
        if (gatewayHeader == null || !gatewayHeader.equalsIgnoreCase("true")) {
            return chain.filter(exchange);
        }

        if (exchange.getRequest().getHeaders().getContentType() == null) {
            log.debug("Request POST sin Content-Type; dejando pasar sin traduccion");
            return chain.filter(exchange);
        }

        return DataBufferUtils.join(exchange.getRequest().getBody())
                .flatMap(dataBuffer -> {
                    GatewayRequest request = requestBodyExtractor.getRequest(exchange, dataBuffer);
                    ServerHttpRequest mutatedRequest = requestDecoratorFactory.getDecorator(request);
                    exchange.getAttributes().put(ServerWebExchangeUtils.GATEWAY_REQUEST_URL_ATTR, mutatedRequest.getURI());
                    if (request.getQueryParams() != null) {
                        request.getQueryParams().clear();
                    }
                    log.info("Proxying request: {} {}", mutatedRequest.getMethod(), mutatedRequest.getURI());
                    return chain.filter(exchange.mutate().request(mutatedRequest).build());
                });
    }
}
