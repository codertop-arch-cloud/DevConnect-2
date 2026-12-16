package com.devconnect.DevConnect.dto.project;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

// Tracks which fields were sent in JSON so omitted fields stay unchanged.
public class PatchProjectRequestDTO {

    @Size(min = 2, max = 150, message = "Project title must be between 2 and 150 characters")
    private String projectTitle;
    private boolean projectTitleProvided;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;
    private boolean descriptionProvided;

    private Long ownerId;
    private boolean ownerIdProvided;

    @URL(message = "Please enter a valid GitHub URL")
    private String githubUrl;
    private boolean githubUrlProvided;

    private List<Long> techStackSkillIds;
    private boolean techStackSkillIdsProvided;

    @Valid
    private List<ProjectMemberRequestDTO> members;
    private boolean membersProvided;

    public PatchProjectRequestDTO() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
        this.projectTitleProvided = true;
    }

    public boolean isProjectTitleProvided() {
        return projectTitleProvided;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionProvided = true;
    }

    public boolean isDescriptionProvided() {
        return descriptionProvided;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdProvided = true;
    }

    public boolean isOwnerIdProvided() {
        return ownerIdProvided;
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

    public List<Long> getTechStackSkillIds() {
        return techStackSkillIds;
    }

    public void setTechStackSkillIds(List<Long> techStackSkillIds) {
        this.techStackSkillIds = techStackSkillIds;
        this.techStackSkillIdsProvided = true;
    }

    public boolean isTechStackSkillIdsProvided() {
        return techStackSkillIdsProvided;
    }

    public List<ProjectMemberRequestDTO> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberRequestDTO> members) {
        this.members = members;
        this.membersProvided = true;
    }

    public boolean isMembersProvided() {
        return membersProvided;
    }
}

