package com.fitness.aiservice.service;


import com.fitness.aiservice.model.Recommendation;
import com.fitness.aiservice.repository.RecommRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RecommService {

    private final RecommRepository recommRepository;


    public List<Recommendation> getAllRecommendation(String userId) {
        return recommRepository.findByUserId(userId);
    }

    public Recommendation getActivityRecomm(String activityId) {
        return recommRepository.findByActivityId(activityId).orElseThrow(()->new RuntimeException("Activity not found"));
    }
}
