package com.gene_archive.validator.domain;
import java.util.List;

public record ValidationResult(String ruleName, ValidationStatus status, List<String> messages) {
}