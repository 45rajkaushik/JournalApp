package com.example.MongoProj.Service;

import com.example.MongoProj.ApiResponse.WeatherResponse;
import com.example.MongoProj.Cache.AppCache;
import com.example.MongoProj.Repository.ConfigJournalAppRepo;
import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WeatherService {

    @Autowired
    AppCache appCache;


    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    RedisService redisService;

    @Value("${weather.api.key}")
    public  String apiKey;

    public WeatherResponse getWeather(String city){
        WeatherResponse weatherResponse=redisService.get("Weather_of_"+city,WeatherResponse.class);
        if(weatherResponse!=null){
            return weatherResponse;
        }
        else{
          String finalApi= appCache.APP_CACHE.get(AppCache.keys.WEATHER_API.toString()).replace("<API_KEY>",apiKey)
                  .replace("<CITY>",city);
          ResponseEntity<WeatherResponse>response=restTemplate.exchange(finalApi, HttpMethod.GET,null, WeatherResponse.class);
          WeatherResponse body=response.getBody();
          if(body!=null){
              redisService.set("Weather_of_"+city,body,300l);
          }
          return  body;
    }
    }
}
