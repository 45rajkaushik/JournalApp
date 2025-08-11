package com.example.MongoProj.Entity;

import com.mongodb.connection.ProxySettings;
import lombok.*;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Document(collection="user")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User  {
    @Indexed(unique = true)
    @NonNull
    private String username;
    @NonNull
    private String password;
    private String Email;
    private Boolean SentimentAnalysis;
    @DBRef
    private List<Journal>journalEntries;
    private List<String>roles;
}
