package lifeapp;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.bson.Document;
import org.bson.types.ObjectId;

/** CRUD nad unosima jednog modula za prijavljenog korisnika. */
public class EntryManager {
    private final MongoCollection<Document> collection =
            MongoDBConnection.getDatabase().getCollection("trackerEntries");
    private final ObjectId userId;
    private final String module;

    public EntryManager(ObjectId userId, String module) {
        this.userId = userId;
        this.module = module;
    }

    /** Sprema novi ili mijenja postojeći unos i vraća njegov ID. */
    public ObjectId save(Entry entry) {
        Document d = entry.toDocument(userId, module);
        if (entry.getId() == null) {
            ObjectId id = new ObjectId();
            d.append("_id", id);
            collection.insertOne(d);
            return id;
        }
        collection.replaceOne(Filters.eq("_id", entry.getId()), d);
        return entry.getId();
    }

    public void delete(Entry entry) {
        collection.deleteOne(Filters.eq("_id", entry.getId()));
    }

    public List<Entry> getAll() {
        List<Entry> list = new ArrayList<>();
        for (Document d : collection.find(Filters.and(Filters.eq("userId", userId), Filters.eq("module", module)))) {
            list.add(Entry.fromDocument(d));
        }
        list.sort(Comparator.comparing(Entry::getDate));
        return list;
    }
}
