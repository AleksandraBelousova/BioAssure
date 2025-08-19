package com.gene_archive.validator;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.gene_archive.validator.config.ValidationConfig;
import com.gene_archive.validator.engine.ValidationEngine;
import com.gene_archive.validator.model.FinalReport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Callable;

@Command(name = "GeneArchiveValidator", mixinStandardHelpOptions = true,
        version = "1.0.0", description = "Validates the integrity and consistency of genomic data packages.")
public class GeneValidatorApp implements Callable<Integer> {

    private static final Logger log = LoggerFactory.getLogger(GeneValidatorApp.class);

    @Option(names = {"-p", "--package-path"}, required = true, description = "The path to the ncbi_dataset directory.")
    private Path packagePath;

    @Option(names = {"-c", "--config"}, description = "Path to a custom YAML configuration file. If not provided, the default config is used.")
    private File configFile;

    @Option(names = {"-o", "--output-report"}, description = "Path to write the JSON report file. If not provided, prints to standard output.")
    private Path reportPath;

    @Override
    public Integer call() {
        log.info("--- GeneArchive Validator v1.0.0 ---");
        try {
            ValidationConfig config = loadConfig();
            log.info("Configuration loaded successfully. Package to validate: {}", packagePath.toAbsolutePath());

            if (!Files.isDirectory(packagePath)) {
                log.error("Package path '{}' is not a valid directory.", packagePath);
                return 2;
            }

            ValidationEngine engine = new ValidationEngine(config, packagePath);
            FinalReport report = engine.validate();

            writeReport(report);

            log.info("Validation complete. Overall Status: {}", report.overallStatus());

            return (report.overallStatus() == FinalReport.Status.PASSED) ? 0 : 1;

        } catch (Exception e) {
            log.error("A critical failure occurred during execution: {}", e.getMessage(), e);
            return 2;
        }
    }

    private ValidationConfig loadConfig() throws IOException {
        ObjectMapper yamlMapper = new ObjectMapper(new YAMLFactory());
        if (configFile != null) {
            log.info("Loading configuration from external file: {}", configFile.getAbsolutePath());
            return yamlMapper.readValue(configFile, ValidationConfig.class);
        } else {
            log.info("Loading default configuration from classpath.");
            try (InputStream is = this.getClass().getClassLoader().getResourceAsStream("config.yml")) {
                if (is == null) throw new IOException("Default config.yml not found in resources.");
                return yamlMapper.readValue(is, ValidationConfig.class);
            }
        }
    }

    private void writeReport(FinalReport report) throws IOException {
        ObjectMapper jsonMapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
        String reportJson = jsonMapper.writeValueAsString(report);

        if (reportPath != null) {
            Files.writeString(reportPath, reportJson);
            log.info("JSON report successfully written to: {}", reportPath.toAbsolutePath());
        } else {
            System.out.println(reportJson);

        }
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new GeneValidatorApp()).execute(args);
        System.exit(exitCode);
    }
}