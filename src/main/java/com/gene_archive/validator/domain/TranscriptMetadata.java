package com.gene_archive.validator.domain;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TranscriptMetadata(
        @JsonProperty("accessionVersion") String accession,
        @JsonProperty("proteinAccession") String proteinAccession,
        @JsonProperty("cds") GenomicLocation cds
) {}