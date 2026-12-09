package com.nexus.backend.ml.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Numeric URL security feature vector sent to the ML Risk Intelligence microservice.
 * Contains only structural and statistical metrics — never transmits passwords, tokens, or raw user content.
 */
public class MlRiskFeatures {

    @JsonProperty("url_length")
    private int urlLength;

    @JsonProperty("host_length")
    private int hostLength;

    @JsonProperty("path_length")
    private int pathLength;

    @JsonProperty("query_length")
    private int queryLength;

    @JsonProperty("dot_count")
    private int dotCount;

    @JsonProperty("subdomain_count")
    private int subdomainCount;

    @JsonProperty("hyphen_count")
    private int hyphenCount;

    @JsonProperty("special_char_count")
    private int specialCharCount;

    @JsonProperty("digit_count")
    private int digitCount;

    @JsonProperty("is_ip_address")
    private int isIpAddress;

    @JsonProperty("is_https")
    private int isHttps;

    @JsonProperty("query_param_count")
    private int queryParamCount;

    @JsonProperty("has_at_symbol")
    private int hasAtSymbol;

    @JsonProperty("has_percent_encoding")
    private int hasPercentEncoding;

    @JsonProperty("suspicious_keyword_count")
    private int suspiciousKeywordCount;

    @JsonProperty("has_suspicious_tld")
    private int hasSuspiciousTld;

    @JsonProperty("has_non_standard_port")
    private int hasNonStandardPort;

    public MlRiskFeatures() {
    }

    public MlRiskFeatures(int urlLength, int hostLength, int pathLength, int queryLength,
                          int dotCount, int subdomainCount, int hyphenCount, int specialCharCount,
                          int digitCount, int isIpAddress, int isHttps, int queryParamCount,
                          int hasAtSymbol, int hasPercentEncoding, int suspiciousKeywordCount,
                          int hasSuspiciousTld, int hasNonStandardPort) {
        this.urlLength = urlLength;
        this.hostLength = hostLength;
        this.pathLength = pathLength;
        this.queryLength = queryLength;
        this.dotCount = dotCount;
        this.subdomainCount = subdomainCount;
        this.hyphenCount = hyphenCount;
        this.specialCharCount = specialCharCount;
        this.digitCount = digitCount;
        this.isIpAddress = isIpAddress;
        this.isHttps = isHttps;
        this.queryParamCount = queryParamCount;
        this.hasAtSymbol = hasAtSymbol;
        this.hasPercentEncoding = hasPercentEncoding;
        this.suspiciousKeywordCount = suspiciousKeywordCount;
        this.hasSuspiciousTld = hasSuspiciousTld;
        this.hasNonStandardPort = hasNonStandardPort;
    }

    // Getters and Setters

    public int getUrlLength() {
        return urlLength;
    }

    public void setUrlLength(int urlLength) {
        this.urlLength = urlLength;
    }

    public int getHostLength() {
        return hostLength;
    }

    public void setHostLength(int hostLength) {
        this.hostLength = hostLength;
    }

    public int getPathLength() {
        return pathLength;
    }

    public void setPathLength(int pathLength) {
        this.pathLength = pathLength;
    }

    public int getQueryLength() {
        return queryLength;
    }

    public void setQueryLength(int queryLength) {
        this.queryLength = queryLength;
    }

    public int getDotCount() {
        return dotCount;
    }

    public void setDotCount(int dotCount) {
        this.dotCount = dotCount;
    }

    public int getSubdomainCount() {
        return subdomainCount;
    }

    public void setSubdomainCount(int subdomainCount) {
        this.subdomainCount = subdomainCount;
    }

    public int getHyphenCount() {
        return hyphenCount;
    }

    public void setHyphenCount(int hyphenCount) {
        this.hyphenCount = hyphenCount;
    }

    public int getSpecialCharCount() {
        return specialCharCount;
    }

    public void setSpecialCharCount(int specialCharCount) {
        this.specialCharCount = specialCharCount;
    }

    public int getDigitCount() {
        return digitCount;
    }

    public void setDigitCount(int digitCount) {
        this.digitCount = digitCount;
    }

    public int getIsIpAddress() {
        return isIpAddress;
    }

    public void setIsIpAddress(int isIpAddress) {
        this.isIpAddress = isIpAddress;
    }

    public int getIsHttps() {
        return isHttps;
    }

    public void setIsHttps(int isHttps) {
        this.isHttps = isHttps;
    }

    public int getQueryParamCount() {
        return queryParamCount;
    }

    public void setQueryParamCount(int queryParamCount) {
        this.queryParamCount = queryParamCount;
    }

    public int getHasAtSymbol() {
        return hasAtSymbol;
    }

    public void setHasAtSymbol(int hasAtSymbol) {
        this.hasAtSymbol = hasAtSymbol;
    }

    public int getHasPercentEncoding() {
        return hasPercentEncoding;
    }

    public void setHasPercentEncoding(int hasPercentEncoding) {
        this.hasPercentEncoding = hasPercentEncoding;
    }

    public int getSuspiciousKeywordCount() {
        return suspiciousKeywordCount;
    }

    public void setSuspiciousKeywordCount(int suspiciousKeywordCount) {
        this.suspiciousKeywordCount = suspiciousKeywordCount;
    }

    public int getHasSuspiciousTld() {
        return hasSuspiciousTld;
    }

    public void setHasSuspiciousTld(int hasSuspiciousTld) {
        this.hasSuspiciousTld = hasSuspiciousTld;
    }

    public int getHasNonStandardPort() {
        return hasNonStandardPort;
    }

    public void setHasNonStandardPort(int hasNonStandardPort) {
        this.hasNonStandardPort = hasNonStandardPort;
    }
}
