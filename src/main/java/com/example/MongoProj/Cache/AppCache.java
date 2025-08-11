package com.example.MongoProj.Cache;

import com.example.MongoProj.Entity.ConfigJournalApp;
import com.example.MongoProj.Repository.ConfigJournalAppRepo;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class AppCache {
    public enum keys {
        WEATHER_API;
    }
    @Autowired
    ConfigJournalAppRepo configJournalAppRepo;

    public Map<String, String> APP_CACHE;

    @PostConstruct
    public void init() {
        try {
            APP_CACHE = new ConcurrentHashMap<>();
            List<ConfigJournalApp> all = configJournalAppRepo.findAll();
            for (ConfigJournalApp configJournalApp : all) {
                APP_CACHE.put(configJournalApp.getKey(), configJournalApp.getValue());
            }
        } catch (Exception e) {
            // Don't crash the app during test/debug
             log.info(("AppCache init failed: " + e.getMessage()));
        }





    }
}