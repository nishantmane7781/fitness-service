package com.fitness.activityservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fitness.activityservice.model.ActivityType;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;


@Data
public class ActivityRequest {
    private String userId;
    private ActivityType type;
    private Integer duration;

    @JsonProperty("caloriesBurned")
    private Integer caloriesBurned;
    private LocalDateTime startTime;
    private Map<String,Object> additionalMatrics;

}
