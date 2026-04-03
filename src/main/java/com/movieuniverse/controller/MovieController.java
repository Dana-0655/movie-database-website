package com.movieuniverse.controller;

import com.movieuniverse.model.Movie;
import com.movieuniverse.service.SearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;
import java.util.List;

@RestController
@RequestMapping("/api/movies")
@CrossOrigin(origins = "*")
public class MovieController {
    
    @Autowired
    private SearchService searchService;
    
    /**
     * Get trending movies (top rated)
     */
    @GetMapping("/trending")
    public ResponseEntity<List<Movie>> getTrendingMovies() {
        List<Movie> movies = searchService.getTrendingMovies();
        return ResponseEntity.ok(movies);
    }
    
    /**
     * Get movie details by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Movie> getMovieById(@PathVariable(name = "id") String id) {
        Optional<Movie> movie = searchService.getMovieById(id);
        if (movie.isPresent()) {
            return ResponseEntity.ok(movie.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
    
    /**
     * Search movies by keyword (title, plot)
     */
    @GetMapping("/search")
    public ResponseEntity<List<Movie>> searchMovies(
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "query", required = false) String query) {
        String searchTerm = (q != null) ? q : query;
        return ResponseEntity.ok(searchService.searchMovies(searchTerm));
    }

    /**
     * Semantic Search using Atlas Vector Search
     */
    @GetMapping("/search/semantic")
    public ResponseEntity<List<Movie>> semanticSearch(
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "query", required = false) String query) {
        String searchTerm = (q != null) ? q : query;
        return ResponseEntity.ok(searchService.semanticSearch(searchTerm));
    }

    /**
     * Autocomplete search
     */
    @GetMapping("/search/autocomplete")
    public ResponseEntity<List<Movie>> autocomplete(
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "query", required = false) String query) {
        String searchTerm = (q != null) ? q : query;
        return ResponseEntity.ok(searchService.autocompleteSearch(searchTerm));
    }

    /**
     * Fuzzy search
     */
    @GetMapping("/search/fuzzy")
    public ResponseEntity<List<Movie>> fuzzySearch(
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "query", required = false) String query) {
        String searchTerm = (q != null) ? q : query;
        return ResponseEntity.ok(searchService.fuzzySearch(searchTerm));
    }

    /**
     * Smart search (multi-field)
     */
    @GetMapping("/search/smart")
    public ResponseEntity<List<Movie>> smartSearch(
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "query", required = false) String query) {
        String searchTerm = (q != null) ? q : query;
        return ResponseEntity.ok(searchService.smartSearch(searchTerm));
    }

    /**
     * Get movies by genre
     */
    @GetMapping("/genre/{genre}")
    public ResponseEntity<List<Movie>> getMoviesByGenre(@PathVariable(name = "genre") String genre) {
        return ResponseEntity.ok(searchService.searchByGenre(genre));
    }

    /**
     * Get all movies with pagination
     */
    @GetMapping
    public ResponseEntity<List<Movie>> getAllMovies() {
        return ResponseEntity.ok(searchService.getAllMovies());
    }

    /**
     * Search movies by genre
     */
    @GetMapping("/search/genre")
    public ResponseEntity<List<Movie>> searchByGenre(@RequestParam(name = "genre") String genre) {
        return ResponseEntity.ok(searchService.searchByGenre(genre));
    }

    /**
     * Search movies by year
     */
    @GetMapping("/search/year")
    public ResponseEntity<List<Movie>> searchByYear(@RequestParam(name = "year") Integer year) {
        return ResponseEntity.ok(searchService.searchByYear(year));
    }

    /**
     * Search movies by minimum IMDB rating
     */
    @GetMapping("/search/rating")
    public ResponseEntity<List<Movie>> searchByRating(@RequestParam(name = "minRating") Double minRating) {
        return ResponseEntity.ok(searchService.searchByRating(minRating));
    }

    /**
     * Lightweight suggestion search for fast autocomplete
     */
    @GetMapping("/search/suggestions")
    public ResponseEntity<List<org.bson.Document>> getSuggestions(
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "query", required = false) String query) {
        String searchTerm = (q != null) ? q : query;
        return ResponseEntity.ok(searchService.getMovieSuggestions(searchTerm));
    }

    /**
     * Get search suggestion for misspelled query
     */
    @GetMapping("/search/suggestion")
    public ResponseEntity<String> getSuggestion(@RequestParam(name = "q", required = false) String q,
                                              @RequestParam(name = "query", required = false) String query) {
        String searchTerm = (q != null) ? q : query;
        String suggestion = searchService.getSearchSuggestion(searchTerm);
        if (suggestion != null) {
            return ResponseEntity.ok(suggestion);
        } else {
            return ResponseEntity.noContent().build();
        }
    }
}

