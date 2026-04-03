package com.movieuniverse.repository;

import com.movieuniverse.model.Movie;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface MovieRepository extends MongoRepository<Movie, String> {
    List<Movie> findByTitle(String title);
    
    @Query("{ 'genres': { $elemMatch: { $regex: ?0, $options: 'i' } } }")
    List<Movie> findByGenresContaining(String genre);
    
    List<Movie> findByYear(Integer year);
    
    @Query("{ 'imdb.rating': { $gte: ?0 } }")
    List<Movie> findByRatingGreaterThan(Double rating);
    
    Optional<Movie> findById(String id);
}
