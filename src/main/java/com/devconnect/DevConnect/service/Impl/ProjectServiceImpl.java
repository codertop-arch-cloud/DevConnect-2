package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillService skillService;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillService skillService) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillService = skillService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll()
                .stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) {
        Project project = findProjectOrThrow(id);
        return ProjectResponseDTO.from(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new BadRequestException("Query parameter 'skill' must not be blank");
        }
        return projectRepository.findDistinctByTechStackSkillName(skill.trim())
                .stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer", "id", developerId);
        }
        return projectRepository.findDistinctByDeveloperId(developerId)
                .stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        String title = request.getProjectTitle().trim();
        Developer owner = findDeveloperOrThrow(request.getOwnerId());

        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperId(title, owner.getDeveloperId())) {
            throw new DuplicateResourceException(
                    "Owner already has a project titled '" + title + "'");
        }

        Project project = new Project();
        project.setProjectTitle(title);
        project.setDescription(request.getDescription().trim());
        project.setOwner(owner);
        project.setGithubUrl(trimToNull(request.getGithubUrl()));

        List<Skill> techStack = skillService.resolveSkillsByIds(request.getTechStackSkillIds());
        project.setTechStack(techStack);

        List<ProjectMember> members = buildMembers(project, request.getMembers());
        project.setMembers(members);

        Project saved = projectRepository.save(project);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO request) {
        Project existing = findProjectOrThrow(id);

        String title = request.getProjectTitle().trim();
        Developer owner = findDeveloperOrThrow(request.getOwnerId());

        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(
                title, owner.getDeveloperId(), id)) {
            throw new DuplicateResourceException(
                    "Owner already has another project titled '" + title + "'");
        }

        existing.setProjectTitle(title);
        existing.setDescription(request.getDescription().trim());
        existing.setOwner(owner);
        existing.setGithubUrl(trimToNull(request.getGithubUrl()));
        existing.setTechStack(skillService.resolveSkillsByIds(request.getTechStackSkillIds()));

        replaceMembers(existing, request.getMembers());

        Project saved = projectRepository.saveAndFlush(existing);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request) {
        Project existing = findProjectOrThrow(id);

        String targetTitle = existing.getProjectTitle();
        Developer targetOwner = existing.getOwner();

        if (request.isProjectTitleProvided()) {
            targetTitle = requireNonBlank(request.getProjectTitle(), "projectTitle");
        }
        if (request.isOwnerIdProvided()) {
            if (request.getOwnerId() == null) {
                throw new BadRequestException("Field 'ownerId' cannot be null");
            }
            targetOwner = findDeveloperOrThrow(request.getOwnerId());
        }

        if ((request.isProjectTitleProvided() || request.isOwnerIdProvided())
                && projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(
                        targetTitle, targetOwner.getDeveloperId(), id)) {
            throw new DuplicateResourceException(
                    "Owner already has another project titled '" + targetTitle + "'");
        }

        existing.setProjectTitle(targetTitle);
        existing.setOwner(targetOwner);

        if (request.isDescriptionProvided()) {
            existing.setDescription(requireNonBlank(request.getDescription(), "description"));
        }
        if (request.isGithubUrlProvided()) {
            existing.setGithubUrl(normalizeNullableString(request.getGithubUrl(), "githubUrl"));
        }
        if (request.isTechStackSkillIdsProvided()) {
            existing.setTechStack(skillService.resolveSkillsByIds(request.getTechStackSkillIds()));
        }
        if (request.isMembersProvided()) {
            replaceMembers(existing, request.getMembers());
        }

        Project saved = projectRepository.saveAndFlush(existing);
        return ProjectResponseDTO.from(saved);
    }

    private Project findProjectOrThrow(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
    }

    private void replaceMembers(Project project, List<ProjectMemberRequestDTO> memberRequests) {
        List<ProjectMember> newMembers = buildMembers(project, memberRequests);
        project.getMembers().clear();
        // Flush deletions before inserting replacements to satisfy unique (developer_id, project_id).
        projectRepository.flush();
        project.getMembers().addAll(newMembers);
    }

    private List<ProjectMember> buildMembers(Project project, List<ProjectMemberRequestDTO> memberRequests) {
        if (memberRequests == null || memberRequests.isEmpty()) {
            return new ArrayList<>();
        }

        Set<Long> seenDeveloperIds = new HashSet<>();
        List<ProjectMember> members = new ArrayList<>(memberRequests.size());
        for (ProjectMemberRequestDTO memberRequest : memberRequests) {
            if (memberRequest.getDeveloperId() == null || memberRequest.getRole() == null) {
                throw new BadRequestException("Each project member requires non-null developerId and role");
            }
            if (!seenDeveloperIds.add(memberRequest.getDeveloperId())) {
                throw new DuplicateResourceException(
                        "Duplicate member developerId in project request: " + memberRequest.getDeveloperId());
            }
            Developer memberDeveloper = findDeveloperOrThrow(memberRequest.getDeveloperId());
            members.add(new ProjectMember(memberDeveloper, project, memberRequest.getRole()));
        }
        return members;
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException("Field '" + fieldName + "' cannot be null or blank");
        }
        return value.trim();
    }

    private static String normalizeNullableString(String value, String fieldName) {
        if (value == null) {
            return null;
        }
        if (value.isBlank()) {
            throw new BadRequestException("Field '" + fieldName + "' cannot be blank; pass null to clear it");
        }
        return value.trim();
    }

    private static String trimToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
