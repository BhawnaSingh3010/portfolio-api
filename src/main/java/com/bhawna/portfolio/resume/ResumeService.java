package com.bhawna.portfolio.resume;

import com.bhawna.portfolio.error.BadRequestException;
import com.bhawna.portfolio.error.NotFoundException;
import com.bhawna.portfolio.portfolio.PortfolioQueryService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

@Service
public class ResumeService {

    private static final byte[] PDF_MAGIC = "%PDF-".getBytes(StandardCharsets.US_ASCII);

    private final ResumeRepository repository;

    public ResumeService(ResumeRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public ResumeFile get() {
        return repository.findById(ResumeFile.SINGLETON_ID)
                .orElseThrow(() -> new NotFoundException("Resume", ResumeFile.SINGLETON_ID));
    }

    @Transactional(readOnly = true)
    public ResumeInfo info() {
        return repository.findInfoById(ResumeFile.SINGLETON_ID).orElse(ResumeInfo.NONE);
    }

    /** Replaces the resume. The file must really be a PDF: checked by its magic bytes, not by the client's claim. */
    @Transactional
    @CacheEvict(cacheNames = PortfolioQueryService.CACHE, allEntries = true)
    public ResumeInfo upload(String originalName, byte[] content) {
        if (content == null || content.length < PDF_MAGIC.length
                || !Arrays.equals(Arrays.copyOf(content, PDF_MAGIC.length), PDF_MAGIC)) {
            throw new BadRequestException("The resume must be a PDF file.");
        }
        ResumeFile file = repository.findById(ResumeFile.SINGLETON_ID).orElseGet(ResumeFile::new);
        file.replaceWith(safeFileName(originalName), content);
        repository.save(file);
        return new ResumeInfo(true, file.getFileName(), file.getSizeBytes(), file.getUploadedAt());
    }

    /** Keeps the name usable in a Content-Disposition header: no paths, quotes or control characters. */
    static String safeFileName(String name) {
        String base = name == null ? "" : name.replaceAll(".*[/\\\\]", "");
        base = base.replaceAll("[^A-Za-z0-9._ -]", "_").trim();
        if (base.isEmpty() || base.equals(".pdf")) {
            base = "resume.pdf";
        }
        if (!base.toLowerCase().endsWith(".pdf")) {
            base = base + ".pdf";
        }
        return base.length() > 120 ? base.substring(base.length() - 120) : base;
    }
}
