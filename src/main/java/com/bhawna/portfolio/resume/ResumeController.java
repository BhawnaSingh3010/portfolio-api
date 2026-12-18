package com.bhawna.portfolio.resume;

import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Duration;

@RestController
public class ResumeController {

    private final ResumeService service;

    public ResumeController(ResumeService service) {
        this.service = service;
    }

    /** Public download of the current resume. */
    @GetMapping("/api/v1/resume")
    public ResponseEntity<byte[]> download() {
        ResumeFile file = service.get();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(file.getFileName()).build().toString())
                .cacheControl(CacheControl.maxAge(Duration.ofMinutes(5)).cachePublic())
                .lastModified(file.getUploadedAt())
                .body(file.getContent());
    }

    /** Admin upload (multipart field "file"); replaces the current resume. Size is capped in application.yml. */
    @PostMapping(path = "/api/v1/admin/resume", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResumeInfo upload(@RequestParam("file") MultipartFile file) throws IOException {
        return service.upload(file.getOriginalFilename(), file.getBytes());
    }
}
