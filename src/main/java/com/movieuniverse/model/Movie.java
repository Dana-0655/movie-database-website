package com.movieuniverse.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import java.util.List;
import java.util.ArrayList;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Document(collection = "movies")
@SuppressWarnings("unchecked")
@CompoundIndexes({
    @CompoundIndex(name = "imdb_rating_desc", def = "{'imdb.rating': -1}")
})
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Movie {
    @Id
    private String id;
    @Indexed
    private String title;
    private String plot;
    @Indexed
    private List<String> genres;
    @Indexed
    private Integer year;
    private Imdb imdb;
    private Integer runtime;
    private List<String> cast;
    private String director;
    private String poster;
    private List<String> languages;
    private List<String> countries;
    private List<String> writers;
    private String type;
    @Field("plot_embedding")
    @JsonIgnore
    private Object plotEmbedding;
    @Field("plot_embedding_voyage_3_large")
    @JsonIgnore
    private Object plotEmbeddingVoyage3Large;
    @JsonIgnore
    private Tomatoes tomatoes;

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPlot() {
        return plot;
    }

    public void setPlot(String plot) {
        this.plot = plot;
    }

    public List<String> getGenres() {
        return genres;
    }

    public void setGenres(List<String> genres) {
        this.genres = genres;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public Double getImdbRating() {
        return (imdb != null) ? imdb.getRating() : null;
    }

    public void setImdbRating(Double imdbRating) {
        if (this.imdb == null) this.imdb = new Imdb();
        this.imdb.setRating(imdbRating);
    }

    public Integer getRuntime() {
        return runtime;
    }

    public void setRuntime(Integer runtime) {
        this.runtime = runtime;
    }

    public List<String> getCast() {
        return cast;
    }

    public void setCast(List<String> cast) {
        this.cast = cast;
    }

    public String getDirector() {
        return director;
    }

    public void setDirector(String director) {
        this.director = director;
    }

    public String getPoster() {
        return poster;
    }

    public void setPoster(String poster) {
        this.poster = poster;
    }

    public List<String> getLanguages() {
        return languages;
    }

    public void setLanguages(List<String> languages) {
        this.languages = languages;
    }

    public List<String> getCountries() {
        return countries;
    }

    public void setCountries(List<String> countries) {
        this.countries = countries;
    }

    public List<String> getWriters() {
        return writers;
    }

    public void setWriters(List<String> writers) {
        this.writers = writers;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public List<Double> getPlotEmbedding() {
        return convertToDoubleList(plotEmbedding);
    }

    public void setPlotEmbedding(Object plotEmbedding) {
        this.plotEmbedding = plotEmbedding;
    }

    public List<Double> getPlotEmbeddingVoyage3Large() {
        return convertToDoubleList(plotEmbeddingVoyage3Large);
    }

    public void setPlotEmbeddingVoyage3Large(Object plotEmbeddingVoyage3Large) {
        this.plotEmbeddingVoyage3Large = plotEmbeddingVoyage3Large;
    }

    private List<Double> convertToDoubleList(Object obj) {
        if (obj == null) return null;
        if (obj instanceof List) {
            try {
                return (List<Double>) obj;
            } catch (Exception e) {
                return null;
            }
        }
        if (obj instanceof org.bson.types.Binary) {
            org.bson.types.Binary bin = (org.bson.types.Binary) obj;
            byte[] bytes = bin.getData();
            if (bytes == null || bytes.length == 0) return null;
            
            List<Double> list = new ArrayList<>();
            ByteBuffer buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
            
            // Try float first (4 bytes)
            if (bytes.length % 4 == 0 && bytes.length % 8 != 0) {
                while (buffer.remaining() >= 4) {
                    list.add((double) buffer.getFloat());
                }
            } else if (bytes.length % 8 == 0) {
                // Try double (8 bytes)
                while (buffer.remaining() >= 8) {
                    list.add(buffer.getDouble());
                }
            } else {
                // Fallback: just read floats as far as possible
                while (buffer.remaining() >= 4) {
                    list.add((double) buffer.getFloat());
                }
            }
            return list;
        }
        return null;
    }

    public Tomatoes getTomatoes() {
        return tomatoes;
    }

    public void setTomatoes(Tomatoes tomatoes) {
        this.tomatoes = tomatoes;
    }

    public Imdb getImdb() {
        return imdb;
    }

    public void setImdb(Imdb imdb) {
        this.imdb = imdb;
    }

    public static class Imdb {
        private Object rating;
        private Object votes;
        private Integer id;

        public Double getRating() {
            if (rating instanceof Number) {
                return ((Number) rating).doubleValue();
            } else if (rating instanceof String) {
                try {
                    return Double.parseDouble((String) rating);
                } catch (Exception e) {
                    return null;
                }
            }
            return null;
        }

        public void setRating(Object rating) {
            this.rating = rating;
        }

        public Integer getVotes() {
            if (votes instanceof Number) {
                return ((Number) votes).intValue();
            } else if (votes instanceof String) {
                try {
                    return Integer.parseInt((String) votes);
                } catch (Exception e) {
                    return null;
                }
            }
            return null;
        }

        public void setVotes(Object votes) {
            this.votes = votes;
        }

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }
    }

    public static class Tomatoes {
        private Viewer viewer;
        private Critic critic;
        private String production;
        private Integer fresh;
        private Integer rotten;

        public static class Viewer {
            private Double rating;
            private Integer numReviews;
            private Integer meter;

            public Double getRating() { return rating; }
            public void setRating(Double rating) { this.rating = rating; }
            public Integer getNumReviews() { return numReviews; }
            public void setNumReviews(Integer numReviews) { this.numReviews = numReviews; }
            public Integer getMeter() { return meter; }
            public void setMeter(Integer meter) { this.meter = meter; }
        }

        public static class Critic {
            private Double rating;
            private Integer numReviews;
            private Integer meter;

            public Double getRating() { return rating; }
            public void setRating(Double rating) { this.rating = rating; }
            public Integer getNumReviews() { return numReviews; }
            public void setNumReviews(Integer numReviews) { this.numReviews = numReviews; }
            public Integer getMeter() { return meter; }
            public void setMeter(Integer meter) { this.meter = meter; }
        }

        public Viewer getViewer() { return viewer; }
        public void setViewer(Viewer viewer) { this.viewer = viewer; }
        public Critic getCritic() { return critic; }
        public void setCritic(Critic critic) { this.critic = critic; }
        public String getProduction() { return production; }
        public void setProduction(String production) { this.production = production; }
        public Integer getFresh() { return fresh; }
        public void setFresh(Integer fresh) { this.fresh = fresh; }
        public Integer getRotten() { return rotten; }
        public void setRotten(Integer rotten) { this.rotten = rotten; }
    }
}
