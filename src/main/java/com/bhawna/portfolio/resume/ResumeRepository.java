package com.bhawna.portfolio.resume;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface ResumeRepository extends JpaRepository<ResumeFile, Long> {

    /** Metadata only, so building the portfolio response never loads the PDF bytes. */
    @Query("select new com.bhawna.portfolio.resume.ResumeInfo(true, r.fileName, r.sizeBytes, r.uploadedAt) "
            + "from ResumeFile r where r.id = :id")
    Optional<ResumeInfo> findInfoById(Long id);
}
