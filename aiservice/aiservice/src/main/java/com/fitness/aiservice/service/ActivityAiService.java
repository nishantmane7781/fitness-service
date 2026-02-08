package com.fitness.aiservice.service;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitness.aiservice.model.Activity;
import com.fitness.aiservice.model.Recommendation;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
@AllArgsConstructor
public class ActivityAiService {

    private final GeminiService geminiService;

    public Recommendation generateResponse(Activity activity){
        String prompt=createPromptForActivity(activity);
        String aiResponse=geminiService.getRecomm(prompt);
        log.info("Prompting activity {}",aiResponse);
        return precessAIResponse(activity,aiResponse);
    }

    private Recommendation precessAIResponse(Activity activity, String aiResponse) {

        try{
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode=mapper.readTree(aiResponse);
            JsonNode textNode=rootNode.path("candidates")
                    .get(0)
                    .path("content")
                    .get("parts")
                    .get(0)
                    .path("text");
            String jsonContent=textNode.asText().replaceAll("```json\\n","")
                    .replaceAll("\\n","")
                    .trim();
            JsonNode analysisJson=mapper.readTree(jsonContent);
            JsonNode analysisNode=analysisJson.path("analysis");
            StringBuilder fullAnalysis=new StringBuilder();
            analysisSection(fullAnalysis,analysisNode,"overall","Overall:");
            analysisSection(fullAnalysis,analysisNode,"pace","Pace:");
            analysisSection(fullAnalysis,analysisNode,"heartRate","Heart rate:");
            analysisSection(fullAnalysis,analysisNode,"caloriesBurned","Calories burned:");

            List<String>improvements=extractImprovements(analysisJson.path("improvements"));
            List<String>suggestions=extractSuggestions(analysisJson.path("suggestions"));
            List<String>safetyGuidlines=extractSafetyGuidlines(analysisJson.path("safety"));

            return Recommendation.builder()
                    .activityId(activity.getId())
                    .userId(activity.getUserId())
                    .type(activity.getType().toString())
                    .recommendation(fullAnalysis.toString().trim())
                    .safety(safetyGuidlines)
                    .suggestions(suggestions)
                    .improvements(improvements)
                    .createdAt(LocalDateTime.now())
                    .build();


        }catch(Exception e){
            e.printStackTrace();
            return createDefaultRecomm(activity);
        }
    }

    private Recommendation createDefaultRecomm(Activity activity) {
        return Recommendation.builder()
                .activityId(activity.getId())
                .userId(activity.getUserId())
                .type(activity.getType().toString())
                .recommendation("Unable to generate detailed analysis")
                .improvements(Collections.singletonList("Continue with your current routine"))
                .suggestions(Collections.singletonList("Consider consulting a fitness consultant"))
                .safety(Arrays.asList(
                        "Always warm up before exercise",
                        "Stay hydrated",
                        "Listen to your body"
                ))
                .createdAt(LocalDateTime.now())
                .build();
    }

    private List<String> extractSafetyGuidlines(JsonNode safetyNode) {

        List<String> safety=new ArrayList<>();
        if(safetyNode.isArray()){
            safetyNode.forEach(item->safety.add(item.asText()));
        }
        return safety.isEmpty()? Collections.singletonList("No specific improvements"):safety;

    }


    private List<String> extractSuggestions(JsonNode suggestionsNode) {
        List<String> suggestions=new ArrayList<>();
        if(suggestionsNode.isArray()){
            suggestionsNode.forEach(suggestion->{
                String area=suggestion.path("workout").asText();
                String recommendation=suggestion.path("description").asText();
                suggestions.add(String.format("%s :%s",area,recommendation));
            });
        }
        return suggestions.isEmpty()? Collections.singletonList("No specific improvements"):suggestions;

    }

    private List<String> extractImprovements(JsonNode improvementsNode) {
        List<String> improvements=new ArrayList<>();
        if(improvementsNode.isArray()){
            improvementsNode.forEach(improvement->{
                String area=improvement.path("area").asText();
                String recommendation=improvement.path("recommendation").asText();
                improvements.add(String.format("%s :%s",area,recommendation));
            });
        }
        return improvements.isEmpty()? Collections.singletonList("No specific improvements"):improvements;
    }

    private void analysisSection(StringBuilder fullAnalysis, JsonNode analysisNode, String key, String s) {
        if(!analysisNode.path(key).isMissingNode()){
            fullAnalysis.append(analysisNode.path(key).asText()).append("\n\n");

        }
    }


    private String createPromptForActivity(Activity activity) {
        return String.format("""
        Analyze this fitness activity and provide detailed recommendations in the following EXACT JSON format:
        {
          "analysis": {
            "overall": "Overall analysis here",
            "pace": "Pace analysis here",
            "heartRate": "Heart rate analysis here",
            "caloriesBurned": "Calories analysis here"
          },
          "improvements": [
            {
              "area": "Area name",
              "recommendation": "Detailed recommendation"
            }
          ],
          "suggestions": [
            {
              "workout": "Workout name",
              "description": "Detailed workout description"
            }
          ],
          "safety": [
            "Safety point 1",
            "Safety point 2"
          ]
        }

        Analyze this activity:
        Activity Type: %s
        Duration: %d minutes
        Calories Burned: %d
        Additional Metrics: %s
        
        Provide detailed analysis focusing on performance, improvements, next workout suggestions, and safety guidelines.
        Ensure the response follows the EXACT JSON format shown above.
        """,
                activity.getType(),
                activity.getDuration(),
                activity.getCaloriesBurned(),
                activity.getAdditionalMatrics() != null ? activity.getAdditionalMatrics().toString() : "No additional metrics"
        );
    }


}
