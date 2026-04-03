package com.movieuniverse.repository;

import com.movieuniverse.model.SearchLog;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SearchLogRepository extends MongoRepository<SearchLog, String> {
    List<SearchLog> findBySearchType(String searchType);
    
    List<SearchLog> findByTimestampBetween(LocalDateTime start, LocalDateTime end);
    
    List<SearchLog> findByIpAddress(String ipAddress);
}
