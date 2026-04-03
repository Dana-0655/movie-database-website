package com.movieuniverse;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import io.github.cdimascio.dotenv.Dotenv;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.HashMap;
import java.util.Map;

public class MovieUpdater {
    public static void main(String[] args) {
        Dotenv dotenv = Dotenv.configure()
                .directory("c:/Users/Saravanan/Desktop/mflix/backend/backend")
                .load();
        String uri = dotenv.get("MONGODB_URI");

        try (MongoClient mongoClient = MongoClients.create(uri)) {
            MongoDatabase database = mongoClient.getDatabase("sample_mflix");
            MongoCollection<Document> collection = database.getCollection("movies");

            Map<String, String> posterUpdates = new HashMap<>();
            posterUpdates.put("573a1398f29313caabcea08d", "assets/posters/legacy_of_rage.png");
            posterUpdates.put("573a1399f29313caabceda32", "assets/posters/dikiy_vostok.png");
            posterUpdates.put("573a13e6f29313caabdc5478", "assets/posters/superbob.png");
            posterUpdates.put("573a13e0f29313caabdbb1ea", "assets/posters/ad_inexplorata.png");
            posterUpdates.put("573a13dcf29313caabdb2dec", "assets/posters/anomalisa.png");

            System.out.println("Updating posters for researched movies...");
            for (Map.Entry<String, String> entry : posterUpdates.entrySet()) {
                collection.updateOne(
                    Filters.eq("_id", new ObjectId(entry.getKey())),
                    Updates.set("poster", entry.getValue())
                );
            }
            System.out.println("Finished poster updates.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
