package com.bhawna.portfolio.portfolio;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

/** Public, read-only API that the portfolio site renders from. */
@RestController
public class PortfolioController {

    private final PortfolioQueryService service;

    public PortfolioController(PortfolioQueryService service) {
        this.service = service;
    }

    /** Short browser cache plus an ETag (see WebConfig), so repeat visits revalidate with a 304. */
    @GetMapping("/api/v1/portfolio")
    public ResponseEntity<PortfolioResponse> portfolio() {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(Duration.ofSeconds(60)).cachePublic())
                .body(service.getPortfolio());
    }
}
