package com.gene_archive.validator.engine.rules;

import com.gene_archive.validator.domain.*;
import com.gene_archive.validator.engine.ValidationRule;
import com.gene_archive.validator.io.FastaParser;
import com.gene_archive.validator.io.JsonlParser;
import com.gene_archive.validator.util.DnaUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class TranslationConsistencyRule implements ValidationRule {
    private static final String RULE_NAME = TranslationConsistencyRule.class.getSimpleName();
    private static final Logger log = LoggerFactory.getLogger(TranslationConsistencyRule.class);

    @Override
    public ValidationResult execute(GenePackage genePackage) {
        try {
            final String geneReferenceSequence = loadGenomicReferenceSequence(genePackage.getGeneFna());
            final Map<String, String> proteinIndex = indexFastaFile(genePackage.getProteinFaa());

            final List<String> messages = new ArrayList<>();
            ValidationStatus status = ValidationStatus.PASSED; // This will now be correctly modified

            try (var parser = new JsonlParser<>(genePackage.getDataReportJsonl(), TranscriptMetadata.class)) {
                // Using a classic while-loop instead of a lambda to modify local state
                while (parser.hasNext()) {
                    TranscriptMetadata transcript = parser.next();
                    String resultMessage = validateSingleTranscript(transcript, geneReferenceSequence, proteinIndex);
                    messages.add(resultMessage);
                    if (resultMessage.contains("FAILED")) {
                        status = ValidationStatus.FAILED; // This is now valid
                    }
                }
            }
            return new ValidationResult(RULE_NAME, status, messages);

        } catch (IOException | UncheckedIOException | IllegalArgumentException e) {
            log.error("Rule {} failed critically.", RULE_NAME, e);
            return new ValidationResult(RULE_NAME, ValidationStatus.FAILED, List.of("Critical error: " + e.getMessage()));
        }
    }

    private String validateSingleTranscript(TranscriptMetadata transcript, String geneSequence, Map<String, String> proteinIndex) {
        final String accession = transcript.accession();
        log.debug("Validating transcript: {}", accession);

        final String expectedProtein = proteinIndex.get(transcript.proteinAccession());
        if (expectedProtein == null) {
            return String.format("Transcript %s: FAILED. Reference protein '%s' not found in protein.faa.", accession, transcript.proteinAccession());
        }

        final GenomicLocation cdsLocation = transcript.cds();
        if (cdsLocation.end() > geneSequence.length()) {
            return String.format("Transcript %s: FAILED. CDS coordinates [%d-%d] are out of bounds for gene sequence of length %d.",
                    accession, cdsLocation.start(), cdsLocation.end(), geneSequence.length());
        }

        String cdsDna = geneSequence.substring((int) cdsLocation.start() - 1, (int) cdsLocation.end());

        if ("-".equals(cdsLocation.strand())) {
            cdsDna = DnaUtils.reverseComplement(cdsDna);
        }

        final String actualProtein = DnaUtils.translate(DnaUtils.transcribe(cdsDna));

        if (actualProtein.equals(expectedProtein)) {
            return String.format("Transcript %s: PASSED", accession);
        }

        return compareAndReportDifference(accession, actualProtein, expectedProtein);
    }

    private String compareAndReportDifference(String accession, String actual, String expected) {
        if (actual.length() != expected.length()) {
            return String.format("Transcript %s: FAILED. Protein length mismatch (Translated: %d, Reference: %d).",
                    accession, actual.length(), expected.length());
        }
        for (int i = 0; i < expected.length(); i++) {
            if (actual.charAt(i) != expected.charAt(i)) {
                return String.format("Transcript %s: FAILED. Mismatch at amino acid position %d (Translated: %c, Reference: %c).",
                        accession, i + 1, actual.charAt(i), expected.charAt(i));
            }
        }
        return String.format("Transcript %s: FAILED. Unknown difference.", accession);
    }

    private Map<String, String> indexFastaFile(Path fastaFile) throws IOException {
        try (FastaParser parser = new FastaParser(fastaFile)) {
            return StreamSupport.stream(((Iterable<FastaRecord>) () -> parser).spliterator(), false)
                    .collect(Collectors.toMap(
                            record -> record.header().split("\\s+", 2)[0],
                            FastaRecord::sequence,
                            (first, second) -> first
                    ));
        }
    }

    private String loadGenomicReferenceSequence(Path geneFnaFile) throws IOException {
        List<FastaRecord> records;
        try (FastaParser parser = new FastaParser(geneFnaFile)) {
            records = StreamSupport.stream(((Iterable<FastaRecord>) () -> parser).spliterator(), false).toList();
        }
        if (records.size() != 1) {
            throw new IllegalArgumentException(String.format(
                    "Critical validation error: gene.fna file must contain exactly one sequence, but found %d.", records.size()
            ));
        }
        return records.get(0).sequence();
    }
}