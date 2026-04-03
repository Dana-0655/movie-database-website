package com.movieuniverse.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import java.time.LocalDateTime;

@Document(collection = "search_logs")
public class SearchLog {
    @Id
    private String id;
    @Indexed
    private String searchQuery;
    @Indexed
    private String searchType; // "keyword", "genre", "year", "rating"
    private Integer resultsCount;
    @Indexed
    private LocalDateTime timestamp;
    @Indexed
    private String ipAddress;
    private Long responseTimeMs;

    public SearchLog() {}

    public SearchLog(String searchQuery, String searchType, Integer resultsCount, String ipAddress, Long responseTimeMs) {
        this.searchQuery = searchQuery;
        this.searchType = searchType;
        this.resultsCount = resultsCount;
        this.timestamp = LocalDateTime.now();
        this.ipAddress = ipAddress;
        this.responseTimeMs = responseTimeMs;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSearchQuery() {
        return searchQuery;
    }

    public void setSearchQuery(String searchQuery) {
        this.searchQuery = searchQuery;
    }

    public String getSearchType() {
        return searchType;
    }

    public void setSearchType(String searchType) {
        this.searchType = searchType;
    }

    public Integer getResultsCount() {
        return resultsCount;
    }

    public void setResultsCount(Integer resultsCount) {
        this.resultsCount = resultsCount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public Long getResponseTimeMs() {
        return responseTimeMs;
    }

    public void setResponseTimeMs(Long responseTimeMs) {
        this.responseTimeMs = responseTimeMs;
    }
}
