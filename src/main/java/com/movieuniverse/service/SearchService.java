package com.movieuniverse.service;

import com.movieuniverse.model.Movie;
import com.movieuniverse.repository.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import org.bson.Document;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;

@Service
public class SearchService {
    
    @Autowired
    private MovieRepository movieRepository;
    
    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private VoyageService voyageService;
    
    /**
     * Unified Search using MongoDB Atlas Search ($search)
     * Searches across title, plot, genres, and cast with fuzzy matching.
     */
    public List<Movie> searchMovies(String keyword) {
        try {
            // Construct $search aggregation stage with compound query for professional relevance
            Document searchStage = new Document("$search", new Document()
                .append("index", "default")
                .append("compound", new Document()
                    .append("should", java.util.Arrays.asList(
                        new Document("autocomplete", new Document()
                            .append("query", keyword)
                            .append("path", "title")
                            .append("fuzzy", new Document("maxEdits", 1))
                            .append("score", new Document("boost", new Document("value", 7)))),
                        new Document("text", new Document()
                            .append("query", keyword)
                            .append("path", java.util.Arrays.asList("title", "plot", "genres", "cast", "director"))
                            .append("fuzzy", new Document("maxEdits", 2))
                            .append("score", new Document("boost", new Document("value", 2))))
                    ))
                ));

            Document projectStage = new Document("$project", new Document()
                .append("title", 1)
                .append("year", 1)
                .append("_id", 1)
            );

            Aggregation agg = Aggregation.newAggregation(
                context -> searchStage,
                context -> projectStage
            );

            return mongoTemplate.aggregate(agg, "movies", Movie.class).getMappedResults();
        } catch (Exception e) {
            System.err.println("Atlas Search failed, falling back to flexible regex: " + e.getMessage());
            // Fallback: splitting keywords for more flexible matching
            String finalKeyword = (keyword != null) ? keyword : "";
            Query q = new Query();
            q.addCriteria(new Criteria().orOperator(
                Criteria.where("title").regex(finalKeyword, "i"),
                Criteria.where("plot").regex(finalKeyword, "i")
            ));
            q.fields().include("title").include("year").include("_id");
            q.limit(20);
            return mongoTemplate.find(q, Movie.class);
        }
    }

    /**
     * Semantic Search using Atlas Vector Search
     */
    public List<Movie> semanticSearch(String keyword) {
        try {
            System.out.println("DEBUG: Semantic Search triggered for keyword: " + keyword);
            List<Double> queryVector = voyageService.getEmbedding(keyword);
            if (queryVector == null) {
                System.out.println("DEBUG: Voyage AI returned null embedding.");
                return java.util.Collections.emptyList();
            }
            System.out.println("DEBUG: Query Vector size: " + queryVector.size());

            // Construct $vectorSearch aggregation stage
            Document vectorSearchStage = new Document("$vectorSearch", new Document()
                .append("index", "vector_index")
                .append("path", "plot_embedding")
                .append("queryVector", queryVector)
                .append("numCandidates", 100)
                .append("limit", 10)
            );

            Document filterStage = new Document("$match", new Document()
                .append("plot", new Document("$exists", true))
                .append("poster", new Document("$exists", true))
                .append("year", new Document("$exists", true))
                .append("imdb.rating", new Document("$gt", 0))
            );

            Document projectStage = new Document("$project", new Document()
                .append("title", 1)
                .append("year", 1)
                .append("_id", 1)
                .append("poster", 1)
                .append("plot", 1)
                .append("imdb", 1)
            );

            Aggregation agg = Aggregation.newAggregation(
                context -> vectorSearchStage,
                context -> filterStage,
                context -> projectStage
            );

            AggregationResults<Movie> results = mongoTemplate.aggregate(agg, "movies", Movie.class);
            List<Movie> movies = results.getMappedResults();
            System.out.println("DEBUG: Semantic Search returned results count: " + movies.size());
            return movies;
        } catch (Exception e) {
            System.err.println("DEBUG: Error in semanticSearch: " + e.getMessage());
            e.printStackTrace();
            return java.util.Collections.emptyList();
        }
    }
    
    /**
     * Autocomplete search using MongoDB Atlas Search (autocomplete operator)
     * Provides real-time suggestions as the user types.
     */
    public List<Movie> autocompleteSearch(String query) {
        try {
            Document autocompleteStage = new Document("$search", new Document()
                .append("index", "default")
                .append("compound", new Document()
                    .append("must", java.util.Collections.singletonList(
                        new Document("autocomplete", new Document()
                            .append("query", query)
                            .append("path", "title")
                            .append("fuzzy", new Document("maxEdits", 1)))
                    ))
                    .append("filter", java.util.Arrays.asList(
                        new Document("exists", new Document("path", "plot")),
                        new Document("exists", new Document("path", "poster")),
                        new Document("exists", new Document("path", "year")),
                        new Document("range", new Document("path", "imdb.rating").append("gt", 0))
                    ))
                ));

            Document projectStage = new Document("$project", new Document()
                .append("title", 1)
                .append("year", 1)
                .append("_id", 1)
                .append("poster", 1)
                .append("plot", 1)
                .append("imdb", 1)
            );

            Aggregation agg = Aggregation.newAggregation(
                context -> autocompleteStage,
                context -> projectStage
            );

            return mongoTemplate.aggregate(agg, "movies", Movie.class).getMappedResults();
        } catch (Exception e) {
            System.err.println("Atlas Autocomplete failed, falling back to regex: " + e.getMessage());
            Query q = new Query();
            q.addCriteria(Criteria.where("title").regex("^" + query, "i")
                .and("plot").exists(true).ne("")
                .and("poster").exists(true).ne("")
                .and("year").gt(0)
                .and("imdb.rating").gt(0));
            q.fields().include("title").include("year").include("_id").include("poster").include("plot").include("imdb");
            q.limit(10);
            return mongoTemplate.find(q, Movie.class);
        }
    }
    
    /**
     * Fuzzy search - now routed to unified Atlas Search
     */
    public List<Movie> fuzzySearch(String query) {
        return searchMovies(query);
    }

    /**
     * Get a single best suggestion for a misspelled query
     */
    public String getSearchSuggestion(String query) {
        if (query == null || query.length() < 3) return null;
        
        // Try to find a movie that starts with the first few letters and HAS data
        String prefix = query.substring(0, Math.min(query.length(), 3));
        Query q = new Query();
        q.addCriteria(Criteria.where("title").regex("^" + prefix, "i")
            .and("plot").exists(true).ne("")
            .and("poster").exists(true).ne("")
            .and("year").gt(0)
            .and("imdb.rating").gt(0));
        q.fields().include("title").include("_id");
        q.limit(1);
        
        List<Movie> results = mongoTemplate.find(q, Movie.class);
        if (!results.isEmpty()) {
            return results.get(0).getTitle();
        }
        return null;
    }
    
    /**
     * Smart search - now routed to Voyage AI Semantic Search
     */
    public List<Movie> smartSearch(String query) {
        return searchMovies(query);
    }
    
    /**
     * Get trending movies (sorted by IMDB rating)
     */
    public List<Movie> getTrendingMovies() {
        Query q = new Query();
        q.addCriteria(Criteria.where("imdb.rating").gt(0)
            .and("plot").exists(true)
            .and("poster").exists(true)
            .and("year").exists(true));
        q.fields().include("title").include("year").include("_id").include("poster").include("plot").include("imdb");
        q.with(Sort.by(Sort.Direction.DESC, "imdb.rating")).limit(10);
        return mongoTemplate.find(q, Movie.class);
    }
    
    /**
     * Search movies by genre using Atlas Search for performance and robustness.
     */
    public List<Movie> searchByGenre(String genre) {
        try {
            Document searchStage = new Document("$search", new Document()
                .append("index", "default")
                .append("compound", new Document()
                    .append("must", java.util.Collections.singletonList(
                        new Document("text", new Document()
                            .append("query", genre)
                            .append("path", "genres"))
                    ))
                    .append("filter", java.util.Arrays.asList(
                        new Document("exists", new Document("path", "plot")),
                        new Document("exists", new Document("path", "poster")),
                        new Document("exists", new Document("path", "year")),
                        new Document("range", new Document("path", "imdb.rating").append("gt", 0))
                    ))
                ));

            Document projectStage = new Document("$project", new Document()
                .append("title", 1)
                .append("year", 1)
                .append("_id", 1)
                .append("poster", 1)
                .append("plot", 1)
                .append("imdb", 1)
            );

            Aggregation agg = Aggregation.newAggregation(
                context -> searchStage,
                context -> projectStage,
                Aggregation.limit(20)
            );

            return mongoTemplate.aggregate(agg, "movies", Movie.class).getMappedResults();
        } catch (Exception e) {
            System.err.println("Genre search failed, falling back to repository: " + e.getMessage());
            Query q = new Query();
            q.addCriteria(Criteria.where("genres").regex(genre, "i"));
            q.fields().include("title").include("year").include("_id");
            q.limit(20);
            return mongoTemplate.find(q, Movie.class);
        }
    }
    
    /**
     * Search movies by year
     */
    public List<Movie> searchByYear(Integer year) {
        Query q = new Query();
        q.addCriteria(Criteria.where("year").is(year));
        q.fields().include("title").include("year").include("_id");
        return mongoTemplate.find(q, Movie.class);
    }
    
    /**
     * Search movies by minimum rating
     */
    public List<Movie> searchByRating(Double minRating) {
        Query q = new Query();
        double rating = (minRating != null) ? minRating : 0.0;
        q.addCriteria(Criteria.where("imdb.rating").gte(rating));
        q.fields().include("title").include("year").include("_id");
        return mongoTemplate.find(q, Movie.class);
    }
    
    /**
     * Get movie by ID
     */
    public Optional<Movie> getMovieById(String id) {
        return movieRepository.findById(id);
    }
    
    /**
     * Lightweight suggestion search returning only titles and IDs for faster autocomplete.
     */
    public List<Document> getMovieSuggestions(String query) {
        try {
            // Using MongoDB Atlas Search for better relevance and fuzzy matching
            Document searchStage = new Document("$search", new Document()
                .append("index", "default")
                .append("compound", new Document()
                    .append("must", java.util.Collections.singletonList(
                        new Document("autocomplete", new Document()
                            .append("query", query)
                            .append("path", "title")
                            .append("fuzzy", new Document("maxEdits", 1)))
                    ))
                    .append("filter", java.util.Arrays.asList(
                        new Document("exists", new Document("path", "plot")),
                        new Document("exists", new Document("path", "poster")),
                        new Document("exists", new Document("path", "year")),
                        new Document("range", new Document("path", "imdb.rating").append("gt", 0))
                    ))
                ));

            // Projection to return all quality metadata for UI verification
            Document projectStage = new Document("$project", new Document()
                .append("title", 1)
                .append("year", 1)
                .append("_id", 1)
                .append("poster", 1)
                .append("plot", 1)
                .append("imdb", 1)
            );

            // Create a custom stage for the overall aggregation pipeline
            Aggregation agg = Aggregation.newAggregation(
                context -> searchStage,
                context -> projectStage,
                Aggregation.limit(10)
            );

            return mongoTemplate.aggregate(agg, "movies", Document.class).getMappedResults();
        } catch (Exception e) {
            System.err.println("Atlas Suggestion search failed, falling back to regex: " + e.getMessage());
            Query q = new Query();
            q.addCriteria(Criteria.where("title").regex("^" + query, "i")
                .and("plot").exists(true).ne("")
                .and("poster").exists(true).ne("")
                .and("year").gt(0)
                .and("imdb.rating").gt(0));
            q.fields().include("title").include("year").include("_id").include("poster").include("plot").include("imdb");
            q.limit(10);
            return mongoTemplate.find(q, Document.class, "movies");
        }
    }


    /**
     * Get all movies
     */
    public List<Movie> getAllMovies() {
        Query q = new Query();
        q.fields().include("title").include("year").include("_id");
        q.limit(50);
        return mongoTemplate.find(q, Movie.class);
    }
}
