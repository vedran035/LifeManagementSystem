package lifeapp;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

/** Jedna zajednička veza s MongoDB bazom. */
public final class MongoDBConnection {
    private static MongoClient client;

    private MongoDBConnection() { }

    public static synchronized MongoDatabase getDatabase() {
        if (client == null) {
            client = MongoClients.create(System.getProperty("mongo.uri", "mongodb://localhost:27017"));
        }
        return client.getDatabase("lifeManagementDB");
    }
}
