package com.example.MongoProj.Controller;

import com.example.MongoProj.Entity.User;
import com.example.MongoProj.Repository.JournalRepo;
import com.example.MongoProj.Service.UserService;
import com.example.MongoProj.Entity.Journal;
import com.example.MongoProj.Service.JournalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.coyote.Response;
import org.bson.types.ObjectId;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.SpringSecurityCoreVersion;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;


@RestController
@RequestMapping("journal")
@Tag(name="Journal APIs",description = "")
public class JournalController {
    @Autowired
     JournalService journalService;
    @Autowired
    UserService userService;



    @GetMapping()
    public String home() {
        return "Welcome To Home";
    }

    @PostMapping
    public ResponseEntity<Void> saveEntry(@RequestBody Journal journal){
        try {
            String username=SecurityContextHolder.getContext().getAuthentication().getName();
            journalService.save(journal,username);
            return new ResponseEntity<>( HttpStatus.CREATED);

        }
        catch (Exception e){
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/getAll" )
    @Operation(summary = "Get All Journal Entries Of User")
    public ResponseEntity<List<Journal>> getAllJournalEntriesOfUser(){
        String username=SecurityContextHolder.getContext().getAuthentication().getName();
        User user=userService.findByUsername(username);
        List<Journal> journalEntries=user.getJournalEntries();
        if(journalEntries!=null && !journalEntries.isEmpty()){
            return new ResponseEntity<>(journalEntries,HttpStatus.OK);
        }
        else{
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("{id}")
    public ResponseEntity<?>findById(@PathVariable String id) {
        ObjectId objectId=new ObjectId(id);
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userService.findByUsername(username);
        List<Journal> collect = user.getJournalEntries().stream().filter(x -> x.getId().equals(objectId)).toList();
        if (!collect.isEmpty()) {
            Optional<Journal> journal = journalService.findById(objectId);
            if (journal.isPresent()) {
                return new ResponseEntity<>(journal.get(), HttpStatus.OK);
            }
        }
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("{id}")
    public ResponseEntity<?> deleteById(@PathVariable ObjectId id) {
        String username=SecurityContextHolder.getContext().getAuthentication().getName();
        if(journalService.deleteById(id,username)){
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        };
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @PutMapping("{id}")
    public ResponseEntity<Journal> update(@PathVariable ObjectId id,@RequestBody Journal newEntry){
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userService.findByUsername(username);
        List<Journal> collect = user.getJournalEntries().stream().filter(x -> x.getId().equals(id)).toList();
        if (!collect.isEmpty()) {
            Optional<Journal> journal = journalService.findById(id);
            if (journal.isPresent()) {
                return new ResponseEntity<>(journalService.update(id,newEntry,username),HttpStatus.ACCEPTED);
            }
        }
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
}
