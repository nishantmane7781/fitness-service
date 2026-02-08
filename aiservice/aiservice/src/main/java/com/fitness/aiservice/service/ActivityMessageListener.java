package com.fitness.aiservice.service;


import com.fitness.aiservice.model.Activity;
import com.fitness.aiservice.model.Recommendation;
import com.fitness.aiservice.repository.RecommRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class ActivityMessageListener {

   private final ActivityAiService activityAiService;
   private final RecommRepository recommRepository;

    @KafkaListener(topics= "${kafka.topic.name}", groupId = "activity-processor-group")
    public void processActivity(Activity activity){

        log.info("Processing activity {}",activity.getUserId());
        Recommendation recoom=activityAiService.generateResponse(activity);
        recommRepository.save(recoom);
    }

}
