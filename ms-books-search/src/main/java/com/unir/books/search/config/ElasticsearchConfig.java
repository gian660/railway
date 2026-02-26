package com.unir.books.search.config;

import org.apache.hc.core5.http.EntityDetails;
import org.apache.hc.core5.http.HttpRequest;
import org.apache.hc.core5.http.HttpResponse;
import org.apache.hc.core5.http.protocol.HttpContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.client.ClientConfiguration;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchConfiguration;
import org.springframework.data.elasticsearch.client.elc.rest5_client.Rest5Clients;
import org.springframework.data.elasticsearch.repository.config.EnableElasticsearchRepositories;

@Configuration
@EnableElasticsearchRepositories(basePackages = "com.unir.books.search.data")
public class ElasticsearchConfig extends ElasticsearchConfiguration {

    @Value("${elasticsearch.host}")
    private String clusterEndpoint;

    @Value("${elasticsearch.credentials.user}")
    private String username;

    @Value("${elasticsearch.credentials.password}")
    private String password;

    @Override
    public ClientConfiguration clientConfiguration() {
        return ClientConfiguration.builder()
                .connectedTo(clusterEndpoint + ":443")
                .usingSsl()
                .withBasicAuth(username, password)
                .withClientConfigurer(Rest5Clients.ElasticsearchHttpClientConfigurationCallback.from(httpAsyncClientBuilder -> {
                    httpAsyncClientBuilder.addRequestInterceptorLast(
                            (HttpRequest request, EntityDetails entity, HttpContext context) -> {
                                request.removeHeaders("Content-Type");
                                request.removeHeaders("Accept");
                                request.addHeader("Content-Type", "application/json");
                                request.addHeader("Accept", "application/json");
                            });
                    httpAsyncClientBuilder.addResponseInterceptorLast(
                            (HttpResponse response, EntityDetails entity, HttpContext context) ->
                                    response.addHeader("X-Elastic-Product", "Elasticsearch"));
                    return httpAsyncClientBuilder;
                }))
                .build();
    }
}
