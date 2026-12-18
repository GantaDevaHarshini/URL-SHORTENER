package com.harshini.shortener.service;

import com.harshini.shortener.model.Link;
import com.harshini.shortener.repository.LinkRepository;
import com.harshini.shortener.util.Base62;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LinkService {

    private final LinkRepository repository;

    public LinkService(LinkRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Link create(String url, LocalDateTime expiresAt) {
        String cleaned = validateUrl(url);
        if (expiresAt != null && expiresAt.isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Expiry must be in the future");
        }
        // 1) insert to obtain a unique ID, 2) derive the code from that ID.
        Link link = repository.save(new Link(cleaned, expiresAt));
        link.setShortCode(Base62.fromId(link.getId()));
        return repository.save(link);
    }

    /**
     * Resolves a code for redirect and records the click.
     * 404 if unknown, 410 Gone if expired.
     */
    public String resolveAndTrack(String code) {
        Link link = repository.findByShortCode(code)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Short link not found"));
        if (link.isExpired()) {
            throw new ResponseStatusException(HttpStatus.GONE, "This short link has expired");
        }
        repository.recordClick(link.getId(), LocalDateTime.now());
        return link.getOriginalUrl();
    }

    @Transactional(readOnly = true)
    public List<Link> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public Link stats(String code) {
        return repository.findByShortCode(code)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Short link not found"));
    }

    private String validateUrl(String raw) {
        String url = raw.trim();
        try {
            URI uri = new URI(url);
            String scheme = uri.getScheme();
            if (scheme == null || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))
                    || uri.getHost() == null) {
                throw new IllegalArgumentException();
            }
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Enter a full URL starting with http:// or https://");
        }
        return url;
    }
}
