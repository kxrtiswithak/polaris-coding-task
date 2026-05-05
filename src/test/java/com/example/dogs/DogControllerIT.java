package com.example.dogs;

import com.example.dogs.dto.DogResponse;
import com.example.dogs.repository.DogRepository;
import io.micronaut.core.type.Argument;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.http.client.exceptions.HttpClientResponseException;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@MicronautTest(transactional = false)
class DogControllerIT {

    @Inject @Client("/") HttpClient client;
    @Inject DogRepository dogRepository;

    private Map<String, Object> baseDog(String name, String badge, String supplier) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", name);
        body.put("breed", "Labrador");
        body.put("supplier", supplier);
        body.put("badgeId", badge);
        body.put("gender", "MALE");
        body.put("birthDate", "2022-01-01");
        body.put("dateAcquired", "2023-01-01");
        body.put("statusCode", "IN_TRAINING");
        return body;
    }

    private DogResponse post(Map<String, Object> body) {
        return client.toBlocking().retrieve(HttpRequest.POST("/api/dogs/", body), DogResponse.class);
    }

    @Test
    void create_get_update_delete_lifecycle() {
        DogResponse created = post(baseDog("Rex", "B-001", "Acme Kennels"));
        assertThat(created.id()).isNotNull();
        assertThat(created.statusCode()).isEqualTo("IN_TRAINING");
        assertThat(created.supplier()).isEqualTo("Acme Kennels");

        DogResponse fetched = client.toBlocking().retrieve("/api/dogs/" + created.id(), DogResponse.class);
        assertThat(fetched.name()).isEqualTo("Rex");

        Map<String, Object> update = baseDog("Rex II", "B-001", "Acme Kennels");
        update.put("statusCode", "RETIRED");
        update.put("leavingDate", "2024-06-01");
        update.put("leavingReasonCode", "RETIRED_REHOUSED");
        update.put("kennellingCharacteristic", "calm");
        DogResponse updated = client.toBlocking().retrieve(
            HttpRequest.PUT("/api/dogs/" + created.id(), update), DogResponse.class);
        assertThat(updated.statusCode()).isEqualTo("RETIRED");
        assertThat(updated.leavingReasonCode()).isEqualTo("RETIRED_REHOUSED");
        assertThat(updated.kennellingCharacteristic()).isEqualTo("calm");

        HttpResponse<?> deleteResp = client.toBlocking().exchange(HttpRequest.DELETE("/api/dogs/" + created.id()));
        assertThat(deleteResp.getStatus().getCode()).isEqualTo(HttpStatus.NO_CONTENT.getCode());

        HttpClientResponseException ex = catchClient(() ->
            client.toBlocking().retrieve("/api/dogs/" + created.id(), DogResponse.class));
        assertThat(ex.getStatus().getCode()).isEqualTo(HttpStatus.NOT_FOUND.getCode());

        assertThat(dogRepository.findById(created.id())).isPresent();
        assertThat(dogRepository.findById(created.id()).get().getDeletedAt()).isNotNull();
    }

    @Test
    void list_excludes_deleted_and_supports_filter_and_pagination() {
        post(baseDog("Buddy", "B-100", "Acme Kennels"));
        post(baseDog("Bella", "B-101", "Acme Kennels"));
        DogResponse rex = post(baseDog("Rex", "B-102", "Other Kennels"));
        client.toBlocking().exchange(HttpRequest.DELETE("/api/dogs/" + rex.id()));

        String filter = URLEncoder.encode("{\"supplier\":\"Acme\"}", StandardCharsets.UTF_8);
        Map<String, Object> page = client.toBlocking().retrieve(
            HttpRequest.GET("/api/dogs/dogs?filter=" + filter + "&size=10"),
            Argument.mapOf(String.class, Object.class));
        assertThat(((Number) page.get("totalSize")).longValue()).isEqualTo(2);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> content = (List<Map<String, Object>>) page.get("content");
        assertThat(content).extracting(d -> d.get("name")).doesNotContain("Rex");
    }

    @Test
    void supplier_get_or_create_reuses_row() {
        DogResponse a = post(baseDog("A", "B-200", "shared kennels"));
        DogResponse b = post(baseDog("B", "B-201", "Shared Kennels"));
        assertThat(a.supplier()).isEqualTo(b.supplier());
    }

    @Test
    void create_with_left_status_requires_leaving_fields() {
        Map<String, Object> body = baseDog("X", "B-300", "Acme");
        body.put("statusCode", "LEFT");
        HttpClientResponseException ex = catchClient(() -> post(body));
        assertThat(ex.getStatus().getCode()).isEqualTo(HttpStatus.BAD_REQUEST.getCode());
    }

    @Test
    void create_with_unknown_status_is_400() {
        Map<String, Object> body = baseDog("X", "B-400", "Acme");
        body.put("statusCode", "TOTALLY_BOGUS");
        HttpClientResponseException ex = catchClient(() -> post(body));
        assertThat(ex.getStatus().getCode()).isEqualTo(HttpStatus.BAD_REQUEST.getCode());
    }

    @Test
    void create_with_in_training_rejects_leaving_fields() {
        Map<String, Object> body = baseDog("X", "B-500", "Acme");
        body.put("leavingDate", "2024-06-01");
        body.put("leavingReasonCode", "DIED");
        HttpClientResponseException ex = catchClient(() -> post(body));
        assertThat(ex.getStatus().getCode()).isEqualTo(HttpStatus.BAD_REQUEST.getCode());
    }

    @Test
    void invalid_filter_json_is_400() {
        HttpClientResponseException ex = catchClient(() ->
            client.toBlocking().retrieve("/api/dogs/dogs?filter=not-json"));
        assertThat(ex.getStatus().getCode()).isEqualTo(HttpStatus.BAD_REQUEST.getCode());
    }

    @Test
    void get_unknown_id_is_404() {
        HttpClientResponseException ex = catchClient(() ->
            client.toBlocking().retrieve("/api/dogs/" + UUID.randomUUID(), DogResponse.class));
        assertThat(ex.getStatus().getCode()).isEqualTo(HttpStatus.NOT_FOUND.getCode());
    }

    private static HttpClientResponseException catchClient(Runnable r) {
        try { r.run(); } catch (HttpClientResponseException e) { return e; }
        throw new AssertionError("expected HttpClientResponseException");
    }
}
