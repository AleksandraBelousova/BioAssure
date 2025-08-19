package com.gene_archive.validator.domain;

import java.nio.file.Files;
import java.nio.file.Path;

public class GenePackage {

    private final Path packageRoot;
    private final Path geneFna;
    private final Path rnaFna;
    private final Path proteinFaa;
    private final Path dataReportJsonl;

    public GenePackage(Path packagePath) {
        if (!Files.isDirectory(packagePath)) {
            throw new IllegalArgumentException("Package path must be an existing directory: " + packagePath);
        }

        this.packageRoot = packagePath;

        this.geneFna = this.packageRoot.resolve("gene.fna");
        this.rnaFna = this.packageRoot.resolve("rna.fna");
        this.proteinFaa = this.packageRoot.resolve("protein.faa");
        this.dataReportJsonl = this.packageRoot.resolve("data_report.jsonl");
    }

    public Path getGeneFna() {
        return geneFna;
    }

    public Path getRnaFna() {
        return rnaFna;
    }

    public Path getProteinFaa() {
        return proteinFaa;
    }
    public Path getDataReportJsonl() {
        return dataReportJsonl;

    }

    public Path getPackageRoot() {
        return packageRoot;
    }
}