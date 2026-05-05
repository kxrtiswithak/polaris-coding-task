package com.example.dogs.web;

import com.example.dogs.dto.DogRequest;
import com.example.dogs.dto.DogResponse;
import com.example.dogs.dto.PageResponse;
import com.example.dogs.mapper.DogMapper;
import com.example.dogs.service.DogService;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.json.JsonMapper;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Delete;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.PathVariable;
import io.micronaut.http.annotation.Post;
import io.micronaut.http.annotation.Put;
import io.micronaut.http.annotation.QueryValue;
import jakarta.validation.Valid;

import java.net.URI;
import java.util.UUID;

@Controller(value = "/api/dogs", produces = MediaType.APPLICATION_JSON, consumes = MediaType.APPLICATION_JSON)
public class DogController {

    private final DogService service;
    private final DogMapper mapper;
    private final JsonMapper jsonMapper;

    public DogController(DogService service, DogMapper mapper, JsonMapper jsonMapper) {
        this.service = service;
        this.mapper = mapper;
        this.jsonMapper = jsonMapper;
    }

    @Post("/")
    public HttpResponse<DogResponse> create(@Body @Valid DogRequest request) {
        DogResponse body = mapper.toResponse(service.create(request));
        return HttpResponse.created(body, URI.create("/api/dogs/" + body.id()));
    }

    @Get("/{id}")
    public DogResponse get(@PathVariable UUID id) {
        return mapper.toResponse(service.get(id));
    }

    @Put("/{id}")
    public DogResponse update(@PathVariable UUID id, @Body @Valid DogRequest request) {
        return mapper.toResponse(service.replace(id, request));
    }

    @Delete("/{id}")
    public HttpResponse<?> delete(@PathVariable UUID id) {
        service.softDelete(id);
        return HttpResponse.noContent();
    }

    @Get("/dogs")
    public PageResponse<DogResponse> list(@QueryValue @Nullable String filter, @Nullable Pageable pageable) {
        Filter f = parseFilter(filter);
        Pageable p = pageable == null ? Pageable.from(0, 20) : pageable;
        Page<com.example.dogs.domain.Dog> page = service.list(f.name, f.breed, f.supplier, p);
        return PageResponse.from(page, mapper::toResponse);
    }

    private Filter parseFilter(String raw) {
        if (raw == null || raw.isBlank() || "{}".equals(raw.trim())) {
            return new Filter(null, null, null);
        }
        try {
            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> map = jsonMapper.readValue(raw, java.util.Map.class);
            return new Filter(asString(map.get("name")), asString(map.get("breed")), asString(map.get("supplier")));
        } catch (Exception e) {
            throw new BadFilterException("filter must be a valid JSON object");
        }
    }

    private static String asString(Object o) {
        return o == null ? null : o.toString();
    }

    private record Filter(String name, String breed, String supplier) {}
}
