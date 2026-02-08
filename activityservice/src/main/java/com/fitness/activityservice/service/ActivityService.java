package com.fitness.activityservice.service;


import com.fitness.activityservice.dto.ActivityRequest;
import com.fitness.activityservice.dto.ActivityResponse;
import com.fitness.activityservice.model.Activity;
import com.fitness.activityservice.repository.ActivityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final UserValidationService userValidate;
    private final KafkaTemplate<String, Activity> kafkaTemplate;

    @Value("${kafka.topic.name}")
    private String topicName;

    private ActivityResponse mapToResponse(Activity saveActivity) {

        ActivityResponse activityResponse=new ActivityResponse();
        activityResponse.setId(saveActivity.getId());
        activityResponse.setUserId(saveActivity.getUserId());
        activityResponse.setType(saveActivity.getType());
        activityResponse.setDuration(saveActivity.getDuration());
        activityResponse.setStartTime(saveActivity.getStartTime());
        activityResponse.setAdditionalMatrics(saveActivity.getAdditionalMatrics());
        activityResponse.setCreatedAt(saveActivity.getCreatedAt());
        activityResponse.setUpdatedAt(saveActivity.getUpdatedAt());
        activityResponse.setCaloriesBurned(saveActivity.getCaloriesBurned());
        return activityResponse;
    }

    public ActivityResponse trackActivity(ActivityRequest request){

        boolean isValiduser=userValidate.validateuser(request.getUserId());

        if(!isValiduser){
            throw new RuntimeException("Invalid user"+request.getUserId());
        }
        Activity activity= Activity.builder()
                .userId(request.getUserId())
                .type(request.getType())
                .duration(request.getDuration())
                .caloriesBurned(request.getCaloriesBurned())
                .startTime(request.getStartTime())
                .additionalMatrics(request.getAdditionalMatrics())
                .build();
        Activity saveActivity=activityRepository.save(activity);
        try{
            kafkaTemplate.send(topicName,saveActivity.getUserId(),saveActivity);
        }catch(Exception e){

        }
        return mapToResponse(saveActivity);
    }

    public List<ActivityResponse> getUserActivities(String userId){
                List<Activity>activities=activityRepository.findAllById(Collections.singleton(userId));
                return activities.stream().map(this::mapToResponse).collect(Collectors.toList());
    }


}
