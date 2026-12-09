package com.nexus.backend.phishing.model;

import java.util.ArrayList;
import java.util.List;

public class MessageFeatures {

    private String rawText;
    private String normalizedText;
    private List<String> extractedUrls = new ArrayList<>();
    private List<String> urgencyKeywords = new ArrayList<>();
    private List<String> threatKeywords = new ArrayList<>();
    private List<String> credentialKeywords = new ArrayList<>();
    private List<String> financialKeywords = new ArrayList<>();
    private List<String> rewardKeywords = new ArrayList<>();
    private List<String> impersonationKeywords = new ArrayList<>();
    private boolean hasExcessivePunctuation;
    private boolean hasUppercaseUrgency;

    public MessageFeatures() {
    }

    public String getRawText() {
        return rawText;
    }

    public void setRawText(String rawText) {
        this.rawText = rawText;
    }

    public String getNormalizedText() {
        return normalizedText;
    }

    public void setNormalizedText(String normalizedText) {
        this.normalizedText = normalizedText;
    }

    public List<String> getExtractedUrls() {
        return extractedUrls;
    }

    public void setExtractedUrls(List<String> extractedUrls) {
        this.extractedUrls = extractedUrls;
    }

    public List<String> getUrgencyKeywords() {
        return urgencyKeywords;
    }

    public void setUrgencyKeywords(List<String> urgencyKeywords) {
        this.urgencyKeywords = urgencyKeywords;
    }

    public List<String> getThreatKeywords() {
        return threatKeywords;
    }

    public void setThreatKeywords(List<String> threatKeywords) {
        this.threatKeywords = threatKeywords;
    }

    public List<String> getCredentialKeywords() {
        return credentialKeywords;
    }

    public void setCredentialKeywords(List<String> credentialKeywords) {
        this.credentialKeywords = credentialKeywords;
    }

    public List<String> getFinancialKeywords() {
        return financialKeywords;
    }

    public void setFinancialKeywords(List<String> financialKeywords) {
        this.financialKeywords = financialKeywords;
    }

    public List<String> getRewardKeywords() {
        return rewardKeywords;
    }

    public void setRewardKeywords(List<String> rewardKeywords) {
        this.rewardKeywords = rewardKeywords;
    }

    public List<String> getImpersonationKeywords() {
        return impersonationKeywords;
    }

    public void setImpersonationKeywords(List<String> impersonationKeywords) {
        this.impersonationKeywords = impersonationKeywords;
    }

    public boolean isHasExcessivePunctuation() {
        return hasExcessivePunctuation;
    }

    public void setHasExcessivePunctuation(boolean hasExcessivePunctuation) {
        this.hasExcessivePunctuation = hasExcessivePunctuation;
    }

    public boolean isHasUppercaseUrgency() {
        return hasUppercaseUrgency;
    }

    public void setHasUppercaseUrgency(boolean hasUppercaseUrgency) {
        this.hasUppercaseUrgency = hasUppercaseUrgency;
    }
}
