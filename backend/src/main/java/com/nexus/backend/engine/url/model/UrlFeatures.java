package com.nexus.backend.engine.url.model;

import java.util.ArrayList;
import java.util.List;

public class UrlFeatures {

    private String rawUrl;
    private String normalizedUrl;
    private String scheme;
    private String host;
    private int port;
    private String path;
    private String query;
    private String fragment;
    private String userInfo;
    private int urlLength;
    private int hostLength;
    private int pathLength;
    private int subdomainCount;
    private boolean isHttps;
    private boolean isHttp;
    private boolean isIpAddress;
    private boolean hasAtSymbol;
    private boolean hasPercentEncoding;
    private boolean hasNonStandardPort;
    private int queryParamCount;
    private List<String> matchedKeywords = new ArrayList<>();
    private String tld;
    private boolean isMalformed;

    public UrlFeatures() {
    }

    public String getRawUrl() {
        return rawUrl;
    }

    public void setRawUrl(String rawUrl) {
        this.rawUrl = rawUrl;
    }

    public String getNormalizedUrl() {
        return normalizedUrl;
    }

    public void setNormalizedUrl(String normalizedUrl) {
        this.normalizedUrl = normalizedUrl;
    }

    public String getScheme() {
        return scheme;
    }

    public void setScheme(String scheme) {
        this.scheme = scheme;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public String getFragment() {
        return fragment;
    }

    public void setFragment(String fragment) {
        this.fragment = fragment;
    }

    public String getUserInfo() {
        return userInfo;
    }

    public void setUserInfo(String userInfo) {
        this.userInfo = userInfo;
    }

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

    public int getSubdomainCount() {
        return subdomainCount;
    }

    public void setSubdomainCount(int subdomainCount) {
        this.subdomainCount = subdomainCount;
    }

    public boolean isHttps() {
        return isHttps;
    }

    public void setHttps(boolean https) {
        isHttps = https;
    }

    public boolean isHttp() {
        return isHttp;
    }

    public void setHttp(boolean http) {
        isHttp = http;
    }

    public boolean isIpAddress() {
        return isIpAddress;
    }

    public void setIpAddress(boolean ipAddress) {
        isIpAddress = ipAddress;
    }

    public boolean isHasAtSymbol() {
        return hasAtSymbol;
    }

    public void setHasAtSymbol(boolean hasAtSymbol) {
        this.hasAtSymbol = hasAtSymbol;
    }

    public boolean isHasPercentEncoding() {
        return hasPercentEncoding;
    }

    public void setHasPercentEncoding(boolean hasPercentEncoding) {
        this.hasPercentEncoding = hasPercentEncoding;
    }

    public boolean isHasNonStandardPort() {
        return hasNonStandardPort;
    }

    public void setHasNonStandardPort(boolean hasNonStandardPort) {
        this.hasNonStandardPort = hasNonStandardPort;
    }

    public int getQueryParamCount() {
        return queryParamCount;
    }

    public void setQueryParamCount(int queryParamCount) {
        this.queryParamCount = queryParamCount;
    }

    public List<String> getMatchedKeywords() {
        return matchedKeywords;
    }

    public void setMatchedKeywords(List<String> matchedKeywords) {
        this.matchedKeywords = matchedKeywords;
    }

    public String getTld() {
        return tld;
    }

    public void setTld(String tld) {
        this.tld = tld;
    }

    public boolean isMalformed() {
        return isMalformed;
    }

    public void setMalformed(boolean malformed) {
        isMalformed = malformed;
    }
}
