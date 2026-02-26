package com.unir.books.search.data;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchAggregation;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchAggregations;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.NativeQueryBuilder;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import com.unir.books.search.controller.model.AggregationDetails;
import com.unir.books.search.controller.model.BooksQueryResponse;
import com.unir.books.search.data.model.Book;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsAggregate;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsBucket;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.TextQueryType;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Repository
@RequiredArgsConstructor
@Slf4j
public class DataAccessRepository {
    private static final String CATEGORY_AGG = "category_agg";
    private static final String AUTHOR_AGG = "author_agg";
    private static final String NAME_SUGGESTION_AGG = "name_suggestion_agg";
    private static final int SUGGESTION_SIZE = 8;

    @Value("${server.fullAddress}")
    private String serverFullAddress;

    private final ElasticsearchOperations elasticClient;

    public Optional<Book> findById(String bookId) {
        return Optional.ofNullable(elasticClient.get(bookId, Book.class));
    }

    @SneakyThrows
    public BooksQueryResponse findBooks(String title, String author, String category, Boolean aggregate) {

        BoolQuery.Builder boolQuery = new BoolQuery.Builder();
        boolean hasFilters = false;

        if (StringUtils.hasText(title)) {
            hasFilters = true;
            boolQuery.must(Query.of(q -> q.multiMatch(mm -> mm
                    .query(title)
                    .fields("name", "description")
                    .operator(Operator.And)
                    .fuzziness("AUTO"))));
        }

        if (StringUtils.hasText(author)) {
            hasFilters = true;
            boolQuery.must(Query.of(q -> q.bool(b -> b
                    .should(s -> s.match(m -> m.field("author").query(author)))
                    .should(s -> s.matchPhrasePrefix(mpp -> mpp.field("author").query(author)))
                    .minimumShouldMatch("1"))));
        }

        if (StringUtils.hasText(category)) {
            hasFilters = true;
            boolQuery.filter(Query.of(q -> q.term(t -> t.field("category").value(category))));
        }

        Query finalQuery = hasFilters
                ? Query.of(q -> q.bool(boolQuery.build()))
                : Query.of(q -> q.matchAll(m -> m));

        NativeQueryBuilder nativeQueryBuilder = NativeQuery.builder()
                .withQuery(finalQuery);

        if (Boolean.TRUE.equals(aggregate)) {
            nativeQueryBuilder
                    .withAggregation(CATEGORY_AGG, Aggregation.of(a -> a
                            .terms(t -> t.field("category").size(1000))))
                    .withAggregation(AUTHOR_AGG, Aggregation.of(a -> a
                            .terms(t -> t.field("author.keyword").size(1000))));
        }

        NativeQuery query = nativeQueryBuilder.build();
        SearchHits<Book> result = elasticClient.search(query, Book.class);

        List<AggregationDetails> responseAggs = new LinkedList<>();

        if (result.hasAggregations()) {
            var aggsContainer = result.getAggregations();
            if (aggsContainer instanceof ElasticsearchAggregations elasticsearchAggregations) {
                addAggregationBuckets(responseAggs, elasticsearchAggregations.get(CATEGORY_AGG), title, author, category, "category");
                addAggregationBuckets(responseAggs, elasticsearchAggregations.get(AUTHOR_AGG), title, author, category, "author");
            }
        }
        return new BooksQueryResponse(result.getSearchHits().stream().map(SearchHit::getContent).toList(),
                responseAggs);
    }

    @SneakyThrows
    public List<String> suggestBooks(String query) {
        if (!StringUtils.hasText(query)) {
            return List.of();
        }

        NativeQuery suggestQuery = NativeQuery.builder()
                .withQuery(Query.of(q -> q.multiMatch(mm -> mm
                        .query(query)
                        .type(TextQueryType.BoolPrefix)
                        .fields("name.autocomplete", "name.autocomplete._2gram", "name.autocomplete._3gram"))))
                .withPageable(PageRequest.of(0, SUGGESTION_SIZE))
                .build();

        List<String> suggestions = elasticClient.search(suggestQuery, Book.class)
                .getSearchHits()
                .stream()
                .map(SearchHit::getContent)
                .map(Book::getTitle)
                .filter(StringUtils::hasText)
                .distinct()
                .limit(SUGGESTION_SIZE)
                .collect(Collectors.toList());

        if (!suggestions.isEmpty()) {
            return suggestions;
        }

        NativeQuery fallbackQuery = NativeQuery.builder()
                .withQuery(Query.of(q -> q.prefix(p -> p.field("name.keyword").value(query).caseInsensitive(true))))
                .withAggregation(NAME_SUGGESTION_AGG, Aggregation.of(a -> a
                        .terms(t -> t.field("name.keyword").size(SUGGESTION_SIZE))))
                .withMaxResults(0)
                .build();

        SearchHits<Book> fallbackResult = elasticClient.search(fallbackQuery, Book.class);
        if (!fallbackResult.hasAggregations()) {
            return List.of();
        }

        var aggsContainer = fallbackResult.getAggregations();
        if (!(aggsContainer instanceof ElasticsearchAggregations elasticsearchAggregations)) {
            return List.of();
        }

        return extractStringTermsKeys(elasticsearchAggregations.get(NAME_SUGGESTION_AGG));
    }

    private void addAggregationBuckets(List<AggregationDetails> target, ElasticsearchAggregation aggregation, String title,
            String author, String category, String fieldName) {
        var termsAgg = aggregation != null && aggregation.aggregation() != null
                ? aggregation.aggregation().getAggregate()
                : null;

        if (termsAgg == null || !termsAgg.isSterms()) {
            return;
        }

        StringTermsAggregate stringTermsAggregate = termsAgg.sterms();
        if (stringTermsAggregate.buckets() == null || stringTermsAggregate.buckets().array() == null) {
            return;
        }

        for (StringTermsBucket bucket : stringTermsAggregate.buckets().array()) {
            target.add(new AggregationDetails(
                    bucket.key().stringValue(),
                    (int) bucket.docCount(),
                    serverFullAddress + "/books?" + fieldName + "=" + bucket.key().stringValue()
                            + getQueryParams(title, author, category, fieldName)));
        }
    }

    private List<String> extractStringTermsKeys(ElasticsearchAggregation aggregation) {
        var termsAgg = aggregation != null && aggregation.aggregation() != null
                ? aggregation.aggregation().getAggregate()
                : null;
        if (termsAgg == null || !termsAgg.isSterms()) {
            return List.of();
        }

        StringTermsAggregate nameAgg = termsAgg.sterms();
        if (nameAgg.buckets() == null || nameAgg.buckets().array() == null) {
            return List.of();
        }

        return nameAgg.buckets().array()
                .stream()
                .map(bucket -> bucket.key().stringValue())
                .filter(StringUtils::hasText)
                .distinct()
                .limit(SUGGESTION_SIZE)
                .collect(Collectors.toList());
    }

    private String getQueryParams(String title, String author, String category) {
        return getQueryParams(title, author, category, null);
    }

    private String getQueryParams(String title, String author, String category, String excludedField) {
        return (StringUtils.hasText(title) && !"title".equals(excludedField) ? "&title=" + title : "")
                + (StringUtils.hasText(author) && !"author".equals(excludedField) ? "&author=" + author : "")
                + (StringUtils.hasText(category) && !"category".equals(excludedField) ? "&category=" + category : "");
    }
}
