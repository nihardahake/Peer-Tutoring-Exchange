package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.exception.DuplicateEmailException;
import edu.sst.peertutoringexchange.exception.InvalidRequestException;
import edu.sst.peertutoringexchange.exception.ResourceNotFoundException;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TutorProfileService {
    private final TutorProfileRepository repository;

    public TutorProfileService(TutorProfileRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public TutorProfileResponse create(TutorProfileCreateRequest request) {
        ensureEmailAvailable(request.email(), null);
        TutorProfile profile = new TutorProfile();
        profile.setName(request.name().trim());
        profile.setEmail(request.email().trim());
        profile.setBio(request.bio());
        profile.setTags(normalizeTags(request.tags()));
        return toResponse(repository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public TutorProfileResponse findById(Long id) {
        return toResponse(requireProfile(id));
    }

    @Transactional
    public TutorProfileResponse replace(Long id, TutorProfileReplaceRequest request) {
        TutorProfile profile = requireProfile(id);
        ensureEmailAvailable(request.email(), id);
        profile.setName(request.name().trim());
        profile.setEmail(request.email().trim());
        profile.setBio(request.bio());
        profile.setTags(normalizeTags(request.tags()));
        return toResponse(repository.save(profile));
    }

    @Transactional
    public TutorProfileResponse patch(Long id, TutorProfilePatchRequest request) {
        TutorProfile profile = requireProfile(id);
        if (request.name() != null) profile.setName(request.name().trim());
        if (request.email() != null) {
            ensureEmailAvailable(request.email(), id);
            profile.setEmail(request.email().trim());
        }
        if (request.bio() != null) profile.setBio(request.bio());
        if (request.tags() != null) profile.setTags(normalizeTags(request.tags()));
        return toResponse(repository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) throw new InvalidRequestException("tag is required");
        return repository.findDistinctByTag(tag.trim()).stream().map(this::toResponse).toList();
    }

    private TutorProfile requireProfile(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tutor profile not found: " + id));
    }

    private void ensureEmailAvailable(String email, Long id) {
        if (email == null) return;
        repository.findByEmailIgnoreCase(email.trim()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) throw new DuplicateEmailException(email);
        });
    }

    private Set<String> normalizeTags(Set<String> tags) {
        if (tags == null) return Set.of();
        return tags.stream()
                .filter(tag -> tag != null && !tag.isBlank())
                .map(tag -> tag.trim().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
    }

    private TutorProfileResponse toResponse(TutorProfile profile) {
        return new TutorProfileResponse(profile.getId(), profile.getName(), profile.getEmail(),
                profile.getBio(), Set.copyOf(profile.getTags()));
    }
}
