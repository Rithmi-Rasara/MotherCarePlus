package com.nibm.mothercare.controller;

import com.nibm.mothercare.entity.PregnantMother;
import com.nibm.mothercare.repository.PregnantMotherRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final PregnantMotherRepository pregnantMotherRepository;

    public UserController(PregnantMotherRepository pregnantMotherRepository) {
        this.pregnantMotherRepository = pregnantMotherRepository;
    }

    @GetMapping("/pregnant-mothers")
    public ResponseEntity<List<PregnantMother>> getPregnantMothers() {
        return ResponseEntity.ok(pregnantMotherRepository.findAll());
    }
}
