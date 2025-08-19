package com.gene_archive.validator.engine;

import com.gene_archive.validator.config.ValidationConfig;
import com.gene_archive.validator.domain.GenePackage;
import com.gene_archive.validator.domain.ValidationResult;
import com.gene_archive.validator.domain.ValidationStatus;
import com.gene_archive.validator.model.FinalReport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.lang.reflect.Constructor;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ValidationEngine {

    private static final Logger log = LoggerFactory.getLogger(ValidationEngine.class);
    private final List<ValidationRule> rules;
    private final GenePackage genePackage;

    public ValidationEngine(ValidationConfig config, Path packagePath) {
        this.genePackage = new GenePackage(packagePath);
        this.rules = new ArrayList<>();

        if (config.getValidationRules() == null || config.getValidationRules().isEmpty()) {
            log.warn("No validation rules specified in the configuration.");
            return;
        }

        for (String ruleClassName : config.getValidationRules()) {
            try {
                log.debug("Attempting to instantiate rule: {}", ruleClassName);
                Class<?> ruleClass = Class.forName(ruleClassName);
                Constructor<?> constructor = ruleClass.getDeclaredConstructor();
                ValidationRule rule = (ValidationRule) constructor.newInstance();
                rules.add(rule);
                log.debug("Successfully instantiated rule: {}", ruleClassName);
            } catch (Exception e) {
                throw new IllegalArgumentException("Failed to instantiate validation rule: " + ruleClassName, e);
            }
        }
    }

    public FinalReport validate() {
        log.info("Starting validation. Executing {} rules.", rules.size());
        List<ValidationResult> results = new ArrayList<>();

        for (ValidationRule rule : rules) {
            String ruleName = rule.getClass().getSimpleName();
            log.info("Executing rule: {} ---", ruleName);
            try {
                ValidationResult result = rule.execute(genePackage);
                results.add(result);
                if (result.status() == ValidationStatus.FAILED) {
                    log.warn("Rule {} FAILED. Reason: {}", ruleName, String.join("; ", result.messages()));
                } else {
                    log.info("Rule {} PASSED.", ruleName);
                }
            } catch (Exception e) {
                log.error("Rule {} threw an unhandled exception. Marking as FAILED.", ruleName, e);
                results.add(new ValidationResult(ruleName, ValidationStatus.FAILED, List.of("Critical error during execution: " + e.getMessage())));
            }
        }

        FinalReport.Status overallStatus = results.stream()
                .anyMatch(r -> r.status() == ValidationStatus.FAILED)
                ? FinalReport.Status.FAILED
                : FinalReport.Status.PASSED;

        log.info("Validation finished. Overall status: {}", overallStatus);
        return new FinalReport(overallStatus, results);
    }
}