package com.example.MongoProj.Entity;

import com.example.MongoProj.Enum.Sentiment;
import lombok.Data;
import lombok.NonNull;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Date;
@Data
@Document(collection="journal")
public class Journal {
    @Id
    private ObjectId id;
    @NonNull
    private String topic;
    private String content;
    private LocalDateTime date;
    Sentiment sentiment;
}
