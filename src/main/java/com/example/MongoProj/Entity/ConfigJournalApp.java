package com.example.MongoProj.Entity;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection= "config_journal_app")
@Getter
@Setter
public class ConfigJournalApp {
    private String key;
    private String value;
}
