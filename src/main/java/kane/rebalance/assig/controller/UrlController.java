package kane.rebalance.assig.controller;

import java.net.URI;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.parameters.RequestBody;
import kane.rebalance.assig.dto.ShortenUrlRequest;
import kane.rebalance.assig.dto.ShortenUrlResponse;
import kane.rebalance.assig.service.UrlShortenerService;

@RestController
public class UrlController {
	private final UrlShortenerService service;

    public UrlController(UrlShortenerService service) {
        this.service = service;
    }

    @PostMapping("/shorten")
    public ResponseEntity<ShortenUrlResponse> shorten(
            @RequestBody ShortenUrlRequest request) {

        String shortUrl = service.shortnerUrl(request.getUrl());
        return ResponseEntity.ok(new ShortenUrlResponse(shortUrl));
    }

    
    @GetMapping("/{shortKey}")
    public ResponseEntity<Void> redirect(@PathVariable String shortKey) {
        String longUrl = service.getOringinalUrl(shortKey);
        return ResponseEntity
                .status(HttpStatus.FOUND)  
                .location(URI.create(longUrl))
                .build();
    }
}
