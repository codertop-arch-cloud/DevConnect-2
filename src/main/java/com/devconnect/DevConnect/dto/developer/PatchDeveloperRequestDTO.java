package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.util.List;

// Tracks which fields were sent in JSON so omitted fields stay unchanged.
public class PatchDeveloperRequestDTO {

    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;
    private boolean nameProvided;

    @Email(message = "Email must be a valid email address.")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;
    private boolean emailProvided;

    @Size(min = 8, max = 16, message = "Phone number must be between 8 and 16 length")
    @Pattern(
            regexp = "^\\+[1-9]\\d{6,14}$",
            message = "Phone number must be in valid E.164 international format (e.g., +919876543210)"
    )
    private String phoneNumber;
    private boolean phoneNumberProvided;

    @Size(max = 2000, message = "Bio must not exceed 2000 characters")
    private String bio;
    private boolean bioProvided;

    @URL(message = "Please enter a valid URL")
    private String githubUrl;
    private boolean githubUrlProvided;

    @URL(message = "Please enter a valid URL")
    private String linkedInUrl;
    private boolean linkedInUrlProvided;

    @Min(value = 0, message = "Years of experience cannot be negative")
    @Max(value = 60, message = "Years of experience cannot exceed 60")
    private Double yearsOfExperience;
    private boolean yearsOfExperienceProvided;

    private List<Long> skillIds;
    private boolean skillIdsProvided;

    public PatchDeveloperRequestDTO() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.nameProvided = true;
    }

    public boolean isNameProvided() {
        return nameProvided;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.emailProvided = true;
    }

    public boolean isEmailProvided() {
        return emailProvided;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        this.phoneNumberProvided = true;
    }

    public boolean isPhoneNumberProvided() {
        return phoneNumberProvided;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
        this.bioProvided = true;
    }

    public boolean isBioProvided() {
        return bioProvided;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
        this.githubUrlProvided = true;
    }

    public boolean isGithubUrlProvided() {
        return githubUrlProvided;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
        this.linkedInUrlProvided = true;
    }

    public boolean isLinkedInUrlProvided() {
        return linkedInUrlProvided;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
        this.yearsOfExperienceProvided = true;
    }

    public boolean isYearsOfExperienceProvided() {
        return yearsOfExperienceProvided;
    }

    public List<Long> getSkillIds() {
        return skillIds;
    }

    public void setSkillIds(List<Long> skillIds) {
        this.skillIds = skillIds;
        this.skillIdsProvided = true;
    }

    public boolean isSkillIdsProvided() {
        return skillIdsProvided;
    }
}

