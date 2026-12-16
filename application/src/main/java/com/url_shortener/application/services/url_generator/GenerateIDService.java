
package com.url_shortener.application.services.url_generator;

import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import com.url_shortener.application.models.CounterDocument;

@Service
public class GenerateIDService {

    private final MongoTemplate mongoTemplate;

    public GenerateIDService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public synchronized String generateID() {

        Query query = new Query(
            Criteria.where("_id").is("urlShortener")
        );

        Update update = new Update().inc("sequence", 1);

        FindAndModifyOptions options = new FindAndModifyOptions()
                .returnNew(true)
                .upsert(true);

        CounterDocument counter = mongoTemplate.findAndModify(
                query,
                update,
                options,
                CounterDocument.class
        );

        return String.valueOf(counter.getSequence());
    }
}
