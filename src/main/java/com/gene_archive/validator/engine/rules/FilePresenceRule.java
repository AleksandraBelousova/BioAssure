package com.gene_archive.validator.engine.rules;

import com.gene_archive.validator.domain.GenePackage;
import com.gene_archive.validator.domain.ValidationResult;
import com.gene_archive.validator.domain.ValidationStatus;
import com.gene_archive.validator.engine.ValidationRule;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class FilePresenceRule implements ValidationRule {
    private static final String RULE_NAME = FilePresenceRule.class.getSimpleName();
    @Override
    public ValidationResult execute(GenePackage genePackage) {
        List<String> errorMessages = new ArrayList<>();
        List<Path> requiredFiles = List.of(
                genePackage.getGeneFna(),
                genePackage.getRnaFna(),
                genePackage.getProteinFaa(),
                genePackage.getDataReportJsonl()
        );

        for (Path file : requiredFiles) {
            if (!Files.exists(file)) {
                errorMessages.add("Missing required file: " + file.getFileName());
            } else if (!Files.isReadable(file)) {
                errorMessages.add("File is not readable: " + file.getFileName());
            }
        }

        if (errorMessages.isEmpty()) {
            return new ValidationResult(RULE_NAME, ValidationStatus.PASSED, List.of("All required files are present and readable."));
        } else {
            return new ValidationResult(RULE_NAME, ValidationStatus.FAILED, errorMessages);
        }
    }
}