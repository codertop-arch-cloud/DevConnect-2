package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillService skillService;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillService skillService) {
        this.developerRepository = developerRepository;
        this.skillService = skillService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll()
                .stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        Developer developer = findDeveloperOrThrow(developerId);
        return DeveloperResponseDTO.from(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill, String name) {
        if (skill == null || skill.isBlank()) {
            throw new BadRequestException("Query parameter 'skill' must not be blank");
        }

        String trimmedSkill = skill.trim();
        List<Developer> matches = (name != null && !name.isBlank())
                ? developerRepository.getDevelopersBySkillAndName(trimmedSkill, name.trim())
                : developerRepository.getDeveloperBySkill(trimmedSkill);

        return matches.stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request) {
        String email = request.getEmail().trim();
        String phone = request.getPhoneNumber().trim();

        if (developerRepository.existsByEmailOrPhoneNumber(email, phone)) {
            throw new DuplicateResourceException(
                    "Developer already exists with the provided email or phone number");
        }

        Developer developer = new Developer();
        developer.setName(request.getName().trim());
        developer.setEmail(email);
        developer.setPhoneNumber(phone);
        developer.setBio(request.getBio().trim());
        developer.setGitHubURL(trimToNull(request.getGithubUrl()));
        developer.setLinkedInURL(trimToNull(request.getLinkedInUrl()));
        developer.setYearsOfExperience(request.getYearsOfExperience());

        List<Skill> skills = skillService.resolveSkillsByIds(request.getSkillIds());
        developer.setSkills(skills);

        Developer saved = developerRepository.save(developer);
        return DeveloperResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, UpdateDeveloperRequestDTO request) {
        Developer existing = findDeveloperOrThrow(developerId);

        String email = request.getEmail().trim();
        String phone = request.getPhoneNumber().trim();
        ensureNoDeveloperConflicts(email, phone, developerId);

        existing.setName(request.getName().trim());
        existing.setEmail(email);
        existing.setPhoneNumber(phone);
        existing.setBio(request.getBio().trim());
        existing.setGitHubURL(trimToNull(request.getGithubUrl()));
        existing.setLinkedInURL(trimToNull(request.getLinkedInUrl()));
        existing.setYearsOfExperience(request.getYearsOfExperience());
        existing.setSkills(skillService.resolveSkillsByIds(request.getSkillIds()));

        Developer saved = developerRepository.saveAndFlush(existing);
        return DeveloperResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO patchDeveloper(Long developerId, PatchDeveloperRequestDTO request) {
        Developer existing = findDeveloperOrThrow(developerId);

        if (request.isNameProvided()) {
            existing.setName(requireNonBlank(request.getName(), "name"));
        }
        if (request.isEmailProvided()) {
            String email = requireNonBlank(request.getEmail(), "email");
            if (developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)) {
                throw new DuplicateResourceException("Another developer already uses email: " + email);
            }
            existing.setEmail(email);
        }
        if (request.isPhoneNumberProvided()) {
            String phone = requireNonBlank(request.getPhoneNumber(), "phoneNumber");
            if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phone, developerId)) {
                throw new DuplicateResourceException("Another developer already uses phoneNumber: " + phone);
            }
            existing.setPhoneNumber(phone);
        }
        if (request.isBioProvided()) {
            existing.setBio(requireNonBlank(request.getBio(), "bio"));
        }
        if (request.isGithubUrlProvided()) {
            existing.setGitHubURL(normalizeNullableString(request.getGithubUrl(), "githubUrl"));
        }
        if (request.isLinkedInUrlProvided()) {
            existing.setLinkedInURL(normalizeNullableString(request.getLinkedInUrl(), "linkedInUrl"));
        }
        if (request.isYearsOfExperienceProvided()) {
            if (request.getYearsOfExperience() == null) {
                throw new BadRequestException("Field 'yearsOfExperience' cannot be null");
            }
            existing.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.isSkillIdsProvided()) {
            existing.setSkills(skillService.resolveSkillsByIds(request.getSkillIds()));
        }

        Developer saved = developerRepository.saveAndFlush(existing);
        return DeveloperResponseDTO.from(saved);
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
    }

    private void ensureNoDeveloperConflicts(String email, String phoneNumber, Long developerId) {
        if (developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)) {
            throw new DuplicateResourceException("Another developer already uses email: " + email);
        }
        if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw new DuplicateResourceException("Another developer already uses phoneNumber: " + phoneNumber);
        }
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
