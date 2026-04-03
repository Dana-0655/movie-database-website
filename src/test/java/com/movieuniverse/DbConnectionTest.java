package com.movieuniverse;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import io.github.cdimascio.dotenv.Dotenv;
import org.bson.Document;
import org.junit.jupiter.api.Test;

public class DbConnectionTest {

    @Test
    public void countMovies() {
        Dotenv dotenv = Dotenv.configure()
                .directory("c:/Users/Saravanan/Desktop/mflix/backend/backend")
                .load();
        String uri = dotenv.get("MONGODB_URI");
        String dbName = dotenv.get("DB_NAME");

        try (MongoClient mongoClient = MongoClients.create(uri)) {
            MongoDatabase database = mongoClient.getDatabase(dbName);
            MongoCollection<Document> collection = database.getCollection("movies");
            long count = collection.countDocuments();
            System.out.println("Total movies in collection: " + count);
        }
    }
}
