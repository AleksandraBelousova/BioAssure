package com.gene_archive.validator.model;
import com.gene_archive.validator.domain.ValidationResult;
import java.util.List;

public record FinalReport(Status overallStatus, List<ValidationResult> results) {
    public enum Status {
        PASSED,
        FAILED
    }
}