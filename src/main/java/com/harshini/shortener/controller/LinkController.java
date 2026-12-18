package com.harshini.shortener.controller;

import com.harshini.shortener.dto.CreateLinkRequest;
import com.harshini.shortener.dto.LinkResponse;
import com.harshini.shortener.service.LinkService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/links")
public class LinkController {

    private final LinkService service;

    public LinkController(LinkService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LinkResponse create(@Valid @RequestBody CreateLinkRequest req) {
        return LinkResponse.from(service.create(req.url(), req.expiresAt()), baseUrl());
    }

    @GetMapping
    public List<LinkResponse> list() {
        String base = baseUrl();
        return service.recent().stream().map(l -> LinkResponse.from(l, base)).toList();
    }

    @GetMapping("/{code}")
    public LinkResponse stats(@PathVariable String code) {
        return LinkResponse.from(service.stats(code), baseUrl());
    }

    private String baseUrl() {
        return ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
    }
}
