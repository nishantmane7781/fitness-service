package com.fitness.aiservice.controller;


import com.fitness.aiservice.model.Recommendation;
import com.fitness.aiservice.service.RecommService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/recomm")
public class RecommendationController {

    private final RecommService recommService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Recommendation>> getRecomm(@PathVariable String userId) {
        System.out.println(recommService.getAllRecommendation(userId));
        return ResponseEntity.ok(recommService.getAllRecommendation(userId));

    }

    @GetMapping("/activity/{activityId}")
    public ResponseEntity<Recommendation> getActivityRecommendation(@PathVariable String activityId) {
        return ResponseEntity.ok(recommService.getActivityRecomm(activityId));
    }
}
