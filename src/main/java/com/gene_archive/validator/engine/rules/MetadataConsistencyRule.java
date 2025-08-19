package com.gene_archive.validator.engine.rules;

import com.gene_archive.validator.domain.FastaRecord;
import com.gene_archive.validator.domain.GenePackage;
import com.gene_archive.validator.domain.TranscriptMetadata;
import com.gene_archive.validator.domain.ValidationResult;
import com.gene_archive.validator.domain.ValidationStatus;
import com.gene_archive.validator.engine.ValidationRule;
import com.gene_archive.validator.io.FastaParser;
import com.gene_archive.validator.io.JsonlParser;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;


public class MetadataConsistencyRule implements ValidationRule {
    private static final String RULE_NAME = MetadataConsistencyRule.class.getSimpleName();

    @Override
    public ValidationResult execute(GenePackage genePackage) {
        try {
            Set<String> rnaAccessions = getAccessionsFromFasta(genePackage.getRnaFna());
            Set<String> proteinAccessions = getAccessionsFromFasta(genePackage.getProteinFaa());
            List<String> errorMessages = new ArrayList<>();
            try (JsonlParser<TranscriptMetadata> parser = new JsonlParser<>(genePackage.getDataReportJsonl(), TranscriptMetadata.class)) {
                parser.forEachRemaining(transcript -> {
                    if (!rnaAccessions.contains(transcript.accession())) {
                        errorMessages.add("Missing RNA sequence for transcript accession: " + transcript.accession());
                    }
                    if (transcript.proteinAccession() != null && !proteinAccessions.contains(transcript.proteinAccession())) {
                        errorMessages.add("Missing Protein sequence for protein accession: " + transcript.proteinAccession() + " (linked to transcript " + transcript.accession() + ")");
                    }
                });
            }

            if (errorMessages.isEmpty()) {
                return new ValidationResult(RULE_NAME, ValidationStatus.PASSED, List.of("All metadata references are consistent."));
            } else {
                return new ValidationResult(RULE_NAME, ValidationStatus.FAILED, errorMessages);
            }

        } catch (IOException | UncheckedIOException e) {
            return new ValidationResult(RULE_NAME, ValidationStatus.FAILED, List.of("Failed to read or parse file: " + e.getMessage()));
        }
    }

    private Set<String> getAccessionsFromFasta(Path fastaFile) throws IOException {
        try (FastaParser parser = new FastaParser(fastaFile)) {
            return StreamSupport.stream(((Iterable<FastaRecord>) () -> parser).spliterator(), false)
                    .map(FastaRecord::header)
                    .map(header -> header.split("\\s+")[0]) // Take only the first part of the header (e.g., "NM_1234.5")
                    .collect(Collectors.toSet());
        }
    }
}