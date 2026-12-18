package com.bhawna.portfolio.resume;

import java.time.Instant;

/** Resume metadata exposed in the public portfolio response; the file itself is at GET /api/v1/resume. */
public record ResumeInfo(boolean available, String fileName, long sizeBytes, Instant uploadedAt) {

    public static final ResumeInfo NONE = new ResumeInfo(false, null, 0, null);
}
