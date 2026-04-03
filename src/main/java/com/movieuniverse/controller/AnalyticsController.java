package com.movieuniverse.controller;

import com.movieuniverse.model.SearchLog;
import com.movieuniverse.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {
    RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, 
    RequestMethod.DELETE, RequestMethod.OPTIONS
})
public class AnalyticsController {
    
    @Autowired
    private AnalyticsService analyticsService;
    
    /**
     * Get all search logs
     */
    @GetMapping("/logs")
    public ResponseEntity<List<SearchLog>> getAllLogs() {
        List<SearchLog> logs = analyticsService.getAllLogs();
        return ResponseEntity.ok(logs);
    }
    
    /**
     * Get search logs by search type
     */
    @GetMapping("/logs/type/{searchType}")
    public ResponseEntity<List<SearchLog>> getLogsBySearchType(@PathVariable String searchType) {
        List<SearchLog> logs = analyticsService.getLogsBySearchType(searchType);
        return ResponseEntity.ok(logs);
    }
    
    /**
     * Get search logs by IP address
     */
    @GetMapping("/logs/ip/{ipAddress}")
    public ResponseEntity<List<SearchLog>> getLogsByIpAddress(@PathVariable String ipAddress) {
        List<SearchLog> logs = analyticsService.getLogsByIpAddress(ipAddress);
        return ResponseEntity.ok(logs);
    }
    
    /**
     * Get search logs within a time range
     */
    @GetMapping("/logs/range")
    public ResponseEntity<List<SearchLog>> getLogsByTimeRange(
            @RequestParam String start,
            @RequestParam String end) {
        LocalDateTime startTime = LocalDateTime.parse(start);
        LocalDateTime endTime = LocalDateTime.parse(end);
        List<SearchLog> logs = analyticsService.getLogsByTimeRange(startTime, endTime);
        return ResponseEntity.ok(logs);
    }
    
    /**
     * Get analytics summary (including dashboard metrics and top trending)
     */
    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getAnalyticsSummary() {
        Map<String, Object> summary = analyticsService.getAnalyticsSummary();
        summary.put("dashboardMetrics", analyticsService.getDashboardMetrics());
        summary.put("topSearchedMovies", analyticsService.getTopTrendingMovies(10));
        return ResponseEntity.ok(summary);
    }

    /**
     * Get top searched queries
     */
    @GetMapping("/top-searched")
    public ResponseEntity<List<Map<String, Object>>> getTopSearched(@RequestParam(name = "limit", defaultValue = "10") int limit) {
        return ResponseEntity.ok(analyticsService.getTopSearchedQueries(limit));
    }
    
    /**
     * Log a search query (from frontend)
     */
    @PostMapping("/logs")
    public ResponseEntity<Void> logSearch(@RequestBody SearchLog log) {
        analyticsService.logSearch(
            log.getSearchQuery(),
            log.getSearchType(),
            log.getResultsCount(),
            log.getIpAddress(),
            log.getResponseTimeMs()
        );
        return ResponseEntity.ok().build();
    }

    /**
     * Delete old logs (older than specified days)
     */
    @DeleteMapping("/logs/cleanup/{daysOld}")
    public ResponseEntity<String> deleteOldLogs(@PathVariable(name = "daysOld") int daysOld) {
        analyticsService.deleteOldLogs(daysOld);
        return ResponseEntity.ok("Old logs deleted successfully");
    }
}

