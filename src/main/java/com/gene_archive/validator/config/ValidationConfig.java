package com.gene_archive.validator.config;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;

public class ValidationConfig {

    @JsonProperty("validationRules")
    private List<String> validationRules;

    @JsonProperty("ruleParameters")
    private Map<String, Object> ruleParameters;

    public List<String> getValidationRules() {
        return validationRules;
    }
    public void setValidationRules(List<String> validationRules) {
        this.validationRules = validationRules;
    }
    public Map<String, Object> getRuleParameters() {
        return ruleParameters;
    }
    public void setRuleParameters(Map<String, Object> ruleParameters) {
        this.ruleParameters = ruleParameters;
    }
}