package com.nibm.mothercare.controller;

import com.nibm.mothercare.entity.ExercisePlan;
import com.nibm.mothercare.entity.NutritionGuide;
import com.nibm.mothercare.repository.ExercisePlanRepository;
import com.nibm.mothercare.repository.NutritionGuideRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class GuideController {

    private final NutritionGuideRepository nutritionGuideRepository;
    private final ExercisePlanRepository exercisePlanRepository;

    public GuideController(
            NutritionGuideRepository nutritionGuideRepository,
            ExercisePlanRepository exercisePlanRepository) {
        this.nutritionGuideRepository = nutritionGuideRepository;
        this.exercisePlanRepository = exercisePlanRepository;
    }

    @GetMapping("/nutrition/guide")
    public ResponseEntity<List<NutritionGuide>> getNutritionGuide() {
        return ResponseEntity.ok(nutritionGuideRepository.findAllByOrderByCreatedAtDesc());
    }

    @GetMapping("/exercise/guide")
    public ResponseEntity<List<ExercisePlan>> getExerciseGuide() {
        return ResponseEntity.ok(exercisePlanRepository.findAllByOrderByCreatedAtDesc());
    }
}
