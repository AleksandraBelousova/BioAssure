package com.gene_archive.validator.engine.rules;

import com.gene_archive.validator.domain.FastaRecord;
import com.gene_archive.validator.domain.GenePackage;
import com.gene_archive.validator.domain.ValidationResult;
import com.gene_archive.validator.domain.ValidationStatus;
import com.gene_archive.validator.engine.ValidationRule;
import com.gene_archive.validator.io.FastaParser;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ValidCharactersRule implements ValidationRule {
    private static final String RULE_NAME = ValidCharactersRule.class.getSimpleName();

    private static final Pattern DNA_PATTERN = Pattern.compile("^[ACGTN]+$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PROTEIN_PATTERN = Pattern.compile("^[ACDEFGHIKLMNPQRSTVWY]+$", Pattern.CASE_INSENSITIVE);

    @Override
    public ValidationResult execute(GenePackage genePackage) {
        List<String> errorMessages = new ArrayList<>();

        try {
            validateFastaFile(genePackage.getGeneFna(), DNA_PATTERN, "DNA/RNA", errorMessages);
            validateFastaFile(genePackage.getRnaFna(), DNA_PATTERN, "DNA/RNA", errorMessages);
            validateFastaFile(genePackage.getProteinFaa(), PROTEIN_PATTERN, "Protein", errorMessages);
        } catch (IOException | UncheckedIOException e) {
            return new ValidationResult(RULE_NAME, ValidationStatus.FAILED,
                    List.of("Error reading or parsing FASTA files: " + e.getMessage()));
        }

        if (errorMessages.isEmpty()) {
            return new ValidationResult(RULE_NAME, ValidationStatus.PASSED,
                    List.of("All sequences contain valid characters."));
        } else {
            return new ValidationResult(RULE_NAME, ValidationStatus.FAILED, errorMessages);
        }
    }

    private void validateFastaFile(Path filePath, Pattern pattern, String type, List<String> errors) throws IOException {
        try (FastaParser parser = new FastaParser(filePath)) {
            parser.forEachRemaining(record -> {
                String sequence = record.sequence();
                if (sequence == null || sequence.isEmpty()) {
                    return;
                }
                if (!pattern.matcher(sequence).matches()) {
                    String accession = record.header().split("\\s+")[0];
                    for (int i = 0; i < sequence.length(); i++) {
                        char c = sequence.charAt(i);
                        String charAsString = String.valueOf(c).toUpperCase();
                        if (type.equals("Protein") ? !"ACDEFGHIKLMNPQRSTVWY".contains(charAsString) : !"ACGTN".contains(charAsString)) {
                            errors.add(String.format("%s sequence %s contains invalid character '%c' at position %d.",
                                    type, accession, c, i + 1));
                            return;
                        }
                    }
                }
            });
        }
    }
}