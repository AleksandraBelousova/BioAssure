package com.gene_archive.validator.domain;
import com.fasterxml.jackson.annotation.JsonProperty;

public record GenomicLocation(
        @JsonProperty("begin") long start,
        @JsonProperty("end") long end,
        String strand
) {}