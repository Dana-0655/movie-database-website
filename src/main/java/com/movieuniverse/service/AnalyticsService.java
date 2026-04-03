package com.movieuniverse.service;

import com.movieuniverse.model.SearchLog;
import com.movieuniverse.repository.MovieRepository;
import com.movieuniverse.repository.SearchLogRepository;
import com.movieuniverse.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

@Service
public class AnalyticsService {
    
    @Autowired
    private SearchLogRepository searchLogRepository;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MongoTemplate mongoTemplate;
    
    /**
     * Log a search query to analytics
     */
    public void logSearch(String query, String searchType, Integer resultCount, String ipAddress, Long responseTimeMs) {
        SearchLog log = new SearchLog(query, searchType, resultCount, ipAddress, responseTimeMs);
        searchLogRepository.save(log);
    }
    
    /**
     * Get all search logs
     */
    public List<SearchLog> getAllLogs() {
        return searchLogRepository.findAll();
    }
    
    /**
     * Get search logs by search type
     */
    public List<SearchLog> getLogsBySearchType(String searchType) {
        return searchLogRepository.findBySearchType(searchType);
    }
    
    /**
     * Get search logs within a time range
     */
    public List<SearchLog> getLogsByTimeRange(LocalDateTime start, LocalDateTime end) {
        return searchLogRepository.findByTimestampBetween(start, end);
    }
    
    /**
     * Get search logs by IP address
     */
    public List<SearchLog> getLogsByIpAddress(String ipAddress) {
        return searchLogRepository.findByIpAddress(ipAddress);
    }
    
    /**
     * Get search analytics summary
     */
    public Map<String, Object> getAnalyticsSummary() {
        Map<String, Object> summary = new HashMap<>();
        List<SearchLog> allLogs = searchLogRepository.findAll();
        
        summary.put("totalSearches", allLogs.size());
        summary.put("averageResultsPerSearch", 
            allLogs.isEmpty() ? 0 : allLogs.stream()
                .mapToInt(SearchLog::getResultsCount)
                .average()
                .orElse(0.0));
        
        summary.put("averageResponseTime", 
            allLogs.isEmpty() ? 0 : allLogs.stream()
                .mapToLong(SearchLog::getResponseTimeMs)
                .average()
                .orElse(0.0));
        
        return summary;
    }
    
    /**
     * Get top searched queries
     */
    public List<Map<String, Object>> getTopSearchedQueries(int limit) {
        List<SearchLog> allLogs = searchLogRepository.findAll();
        Map<String, Integer> counts = new HashMap<>();
        
        for (SearchLog log : allLogs) {
            String query = log.getSearchQuery();
            if (query != null && !query.trim().isEmpty()) {
                query = query.trim().toLowerCase();
                counts.put(query, counts.getOrDefault(query, 0) + 1);
            }
        }
        
        return counts.entrySet().stream()
            .map(entry -> {
                Map<String, Object> map = new HashMap<>();
                map.put("query", entry.getKey());
                map.put("count", entry.getValue());
                return map;
            })
            .sorted((a, b) -> (Integer)b.get("count") - (Integer)a.get("count"))
            .limit(limit)
            .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Get dashboard metrics
     */
    public Map<String, Object> getDashboardMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        
        // Movie metrics
        long totalMovies = movieRepository.count();
        metrics.put("totalMovies", totalMovies);
        
        // Mocking new additions as we don't have proper timestamps in the model
        // In a real app, we'd query by a createdAt field
        metrics.put("newAdditionsWeekly", 12); 
        metrics.put("newAdditionsMonthly", 45);
        
        // User metrics
        long totalUsers = userRepository.count();
        metrics.put("totalUsers", totalUsers);
        
        // Active users (unique IP proxy for last 24h)
        LocalDateTime twentyFourHoursAgo = LocalDateTime.now().minusDays(1);
        List<SearchLog> recentLogs = searchLogRepository.findByTimestampBetween(
            twentyFourHoursAgo, LocalDateTime.now());
        long activeUsers = recentLogs.stream()
            .map(SearchLog::getIpAddress)
            .distinct()
            .count();
        metrics.put("activeUsers", activeUsers);
        
        return metrics;
    }

    /**
     * Get top trending movies (by search frequency)
     */
    public List<Map<String, Object>> getTopTrendingMovies(int limit) {
        List<SearchLog> allLogs = searchLogRepository.findAll();
        Map<String, Integer> counts = new HashMap<>();
        
        for (SearchLog log : allLogs) {
            String query = log.getSearchQuery();
            if (query != null && !query.trim().isEmpty()) {
                query = query.trim();
                counts.put(query, counts.getOrDefault(query, 0) + 1);
            }
        }
        
        return counts.entrySet().stream()
            .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
            .map(entry -> {
                Map<String, Object> map = new HashMap<>();
                String title = entry.getKey();
                map.put("title", title);
                map.put("count", entry.getValue());
                
                // Fetch only necessary fields for trending movie analytics
                Query q = new Query(Criteria.where("title").is(title));
                q.fields().include("title").include("year").include("imdb.rating");
                List<com.movieuniverse.model.Movie> movies = mongoTemplate.find(q, com.movieuniverse.model.Movie.class);
                
                if (!movies.isEmpty()) {
                    com.movieuniverse.model.Movie movie = movies.get(0);
                    map.put("year", movie.getYear()); // Added missing year for complete data
                    if (movie.getImdb() != null && movie.getImdb().getRating() != null) {
                        map.put("rating", movie.getImdb().getRating());
                    } else {
                        map.put("rating", "N/A");
                    }
                    map.put("isValidMovie", true);
                } else {
                    map.put("rating", "N/A");
                    map.put("year", "N/A");
                    map.put("isValidMovie", false);
                }
                
                return map;
            })
            .filter(map -> (boolean) map.get("isValidMovie")) // IMPORTANT: Removes searches that aren't exact movie titles
            .limit(limit)
            .collect(Collectors.toList());
    }


    /**
     * Get top rated movies by IMDb rating
     */
    public List<Map<String, Object>> getTopRatedMovies(int limit) {
        Query query = new Query();
        query.addCriteria(Criteria.where("imdb.rating").exists(true).ne(null).ne("N/A").ne(""));
        query.with(Sort.by(Sort.Direction.DESC, "imdb.rating"));
        query.limit(limit);
        
        return mongoTemplate.find(query, com.movieuniverse.model.Movie.class)
            .stream()
            .map(m -> {
                Map<String, Object> map = new HashMap<>();
                map.put("title", m.getTitle());
                map.put("rating", m.getImdbRating());
                return map;
            })
            .collect(Collectors.toList());
    }

    /**
     * Delete old search logs (older than specified days)
     */
    public void deleteOldLogs(int daysOld) {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(daysOld);
        List<SearchLog> oldLogs = searchLogRepository.findByTimestampBetween(
            LocalDateTime.of(1970, 1, 1, 0, 0), 
            cutoff
        );
        searchLogRepository.deleteAll(oldLogs);
    }
}

