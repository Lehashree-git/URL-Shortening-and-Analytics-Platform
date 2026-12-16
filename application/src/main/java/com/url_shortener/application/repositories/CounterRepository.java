
package com.url_shortener.application.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;
import com.url_shortener.application.models.CounterDocument;

public interface CounterRepository extends MongoRepository<CounterDocument, String> {
}
