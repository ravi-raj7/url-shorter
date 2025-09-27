package org.rasatech.urlshortner.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.coyote.Response;
import org.rasatech.urlshortner.dto.Url;
import org.rasatech.urlshortner.service.UrlService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("api/v1/url-shorten")
public class UrlRequestController {

    private static final Logger LOG = LoggerFactory.getLogger(UrlRequestController.class);
    private final UrlService urlService;

    public UrlRequestController(UrlService urlService) {
        this.urlService = urlService;
    }

    /********* create short url *************/
    @PostMapping(value = "/generate-short-url", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> createShortUrl(@RequestBody String url, HttpServletRequest request) {
        LOG.info("Generating short url by : {} ", request.getRemoteHost());
        String shortUrl = urlService.createShortUrl(url);
        return new ResponseEntity<>(shortUrl, HttpStatus.OK);
    }

    /*********** get original url ***********/
    @GetMapping(value = "/original-url/{shortcode}")
    public ResponseEntity<String> getOriginalUrl(@PathVariable String shortcode){
        LOG.info("Getting original url for short code : {} ", shortcode);
        Optional<Url> urlData = urlService.incrementAccessCount(shortcode);
        Optional<Url> originalUrl = urlService.findOriginalUrl(shortcode);
        String url = originalUrl.get().getUrl();
        return new ResponseEntity<>(url, HttpStatus.OK);
    }
}
