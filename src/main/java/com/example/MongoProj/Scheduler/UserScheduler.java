package com.example.MongoProj.Scheduler;

import com.example.MongoProj.Entity.Journal;
import com.example.MongoProj.Entity.User;
import com.example.MongoProj.Enum.Sentiment;
import com.example.MongoProj.Repository.UserRepositoryImpl;
import com.example.MongoProj.Service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class UserScheduler {

    @Autowired
    UserRepositoryImpl userRepositoryImpl;

    @Autowired
    EmailService emailService;


    @Scheduled(cron="0 * * ? * *")
    public void fetchUsersAndSendSaEmails(){
         List<User> users=userRepositoryImpl.getUserForSA();
        for(User u: users){
            List<Journal>journals=u.getJournalEntries();
            List<Sentiment>sentiments=journals.stream().filter(x->x.getDate().isAfter(LocalDateTime.now().minus(7, ChronoUnit.DAYS))).map(x->x.getSentiment()).collect(Collectors.toList());
            Map<Sentiment,Integer> sentimentCount=new HashMap<>();
            for(Sentiment sentiment:sentiments){
                if(sentiment!=null){
                    sentimentCount.put(sentiment,sentimentCount.getOrDefault(sentiment,0)+1);
                }
                Sentiment mostFrequentSentiment=null;
                int maxCount=0;
                for(Map.Entry<Sentiment,Integer>entry:sentimentCount.entrySet()){
                    if(entry.getValue()>maxCount){
                        maxCount=entry.getValue();
                        mostFrequentSentiment=entry.getKey();
                    }
                }
                if(mostFrequentSentiment!=null){
                    emailService.sendEmail(u.getEmail(),"Sentiment Analysis",mostFrequentSentiment.toString());
                }
            }
        }
    }
}
