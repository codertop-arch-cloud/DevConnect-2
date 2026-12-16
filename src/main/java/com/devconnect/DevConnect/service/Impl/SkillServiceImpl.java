package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.skill.CreateSkillRequestDTO;
import com.devconnect.DevConnect.dto.skill.SkillResponseDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SkillServiceImpl implements SkillService {

    private final SkillRepository skillRepository;

    public SkillServiceImpl(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SkillResponseDTO> getAllSkills() {
        return skillRepository.findAllByOrderByIdAsc()
                .stream()
                .map(SkillResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public SkillResponseDTO createSkill(CreateSkillRequestDTO request) {
        String trimmedName = request.getName().trim();
        if (skillRepository.existsByNameIgnoreCase(trimmedName)) {
            throw new DuplicateResourceException("Skill already exists with name: " + trimmedName);
        }

        Skill skill = new Skill(trimmedName, request.getCategory().trim());
        Skill saved = skillRepository.save(skill);
        return SkillResponseDTO.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Skill> resolveSkillsByIds(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }

        Set<Long> uniqueIds = new LinkedHashSet<>(skillIds);
        Map<Long, Skill> byId = skillRepository.findAllById(uniqueIds)
                .stream()
                .collect(Collectors.toMap(Skill::getId, Function.identity()));

        List<Skill> resolved = new ArrayList<>(uniqueIds.size());
        for (Long id : uniqueIds) {
            Skill skill = byId.get(id);
            if (skill == null) {
                throw new ResourceNotFoundException("Skill", "id", id);
            }
            resolved.add(skill);
        }
        return resolved;
    }
}

