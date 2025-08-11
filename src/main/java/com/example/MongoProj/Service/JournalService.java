package com.example.MongoProj.Service;
import java.time.LocalDateTime;
import java.util.List;

import ch.qos.logback.core.net.SyslogOutputStream;
import com.example.MongoProj.Entity.Journal;
import com.example.MongoProj.Entity.User;
import com.example.MongoProj.Repository.JournalRepo;
import org.bson.types.ObjectId;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;


@Service
public class JournalService {
    @Autowired
    private JournalRepo journalRepo;

    @Autowired
    private UserService userService;

    public List<Journal> findAll() {
        return journalRepo.findAll();
    }


    @Transactional
    public void save(Journal journal, String username) throws Exception {
        try {
            journal.setDate(LocalDateTime.now());
            Journal j = journalRepo.save(journal);
            User user = userService.findByUsername(username);
            if (user != null) {
                user.getJournalEntries().add(j);
                userService.save(user);
            }
        } catch (Exception e) {
            throw new Exception("transaction aborted");
        }
    }

    public Optional<Journal> findById(ObjectId id){
        return journalRepo.findById(id);
    }

    @Transactional
    public boolean deleteById(ObjectId id, String username) {
        boolean removed=false;
        try {
            User user = userService.findByUsername(username);
            removed = user.getJournalEntries().removeIf(x -> x.getId().equals(id));
            if (removed) {
                userService.save(user);
                journalRepo.deleteById(id);
            }
        }
        catch(Exception e){
            throw new RuntimeException("Not Found");
        }
        return removed;
    }

    public Journal update(ObjectId id, Journal newEntry, String username) {
        Journal oldEntry = journalRepo.findById(id).orElse(null);
        if (oldEntry != null) {
            oldEntry.setTopic(newEntry.getTopic() != null && !newEntry.getTopic().isBlank() ? newEntry.getTopic() : oldEntry.getTopic());
            oldEntry.setContent(newEntry.getContent() != null && !newEntry.getContent().isBlank() ? newEntry.getContent() : oldEntry.getContent());
            journalRepo.save(oldEntry);
        }
        return oldEntry;
    }
}
