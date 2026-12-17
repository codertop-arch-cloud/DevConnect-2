package com.devconnect.DevConnect.config;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

// Seeds initial skills if the skills table is empty on startup.
@Component
public class DataInitializer implements CommandLineRunner {

    private final SkillRepository skillRepository;

    public DataInitializer(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Override
    public void run(String... args) {
        if (skillRepository.count() > 0) {
            return;
        }
        skillRepository.saveAll(List.of(
                new Skill("Java", "Language"),
                new Skill("Spring Boot", "Framework"),
                new Skill("PostgreSQL", "Database"),
                new Skill("React", "Frontend"),
                new Skill("Python", "Language"),
                new Skill("Docker", "DevOps"),
                new Skill("TypeScript", "Language"),
                new Skill("Node.js", "Runtime")
        ));
    }
}

