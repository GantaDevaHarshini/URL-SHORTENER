package com.harshini.shortener.controller;

import com.harshini.shortener.service.LinkService;
import java.net.URI;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RedirectController {

    private final LinkService service;

    public RedirectController(LinkService service) {
        this.service = service;
    }

    /** 302 (temporary) so every visit hits the server and can be counted. */
    @GetMapping("/{code:[0-9A-Za-z]{6,12}}")
    public ResponseEntity<Void> redirect(@PathVariable String code) {
        String target = service.resolveAndTrack(code);
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(target))
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .build();
    }
}
