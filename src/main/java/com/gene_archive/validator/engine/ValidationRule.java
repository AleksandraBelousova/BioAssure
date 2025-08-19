package com.gene_archive.validator.engine;
import com.gene_archive.validator.domain.GenePackage;
import com.gene_archive.validator.domain.ValidationResult;
@FunctionalInterface
public interface ValidationRule {
    ValidationResult execute(GenePackage genePackage);

}