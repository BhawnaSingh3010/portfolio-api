package com.bhawna.portfolio.resume;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * The current resume PDF (single row, id 1). Stored in the database rather than on disk because container
 * hosts such as Render have an ephemeral filesystem that is wiped on every deploy.
 */
@Entity
@Table(name = "resume_file")
public class ResumeFile {

    public static final long SINGLETON_ID = 1L;

    @Id
    private Long id = SINGLETON_ID;

    @Column(nullable = false)
    private String fileName;
    @Column(nullable = false)
    private String contentType;
    @Column(nullable = false)
    private byte[] content;
    private long sizeBytes;
    @Column(nullable = false)
    private Instant uploadedAt;

    public void replaceWith(String fileName, byte[] content) {
        this.fileName = fileName;
        this.contentType = "application/pdf";
        this.content = content;
        this.sizeBytes = content.length;
        this.uploadedAt = Instant.now();
    }

    public String getFileName() {
        return fileName;
    }

    public String getContentType() {
        return contentType;
    }

    public byte[] getContent() {
        return content;
    }

    public long getSizeBytes() {
        return sizeBytes;
    }

    public Instant getUploadedAt() {
        return uploadedAt;
    }
}
