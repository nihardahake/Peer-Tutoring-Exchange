package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.exception.DuplicateEmailException;
import edu.sst.peertutoringexchange.exception.ResourceNotFoundException;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TutorProfileServiceTest {
    private TutorProfileRepository repository;
    private TutorProfileService service;

    @BeforeEach
    void setUp() {
        repository = mock(TutorProfileRepository.class);
        service = new TutorProfileService(repository);
    }

    @Test
    void createListAndRetrieveProfile() {
        TutorProfile profile = profile(1L, "Asha Rao", "asha@example.test", "Teaches Java", "java");
        when(repository.findByEmailIgnoreCase("asha@example.test")).thenReturn(Optional.empty());
        when(repository.save(any(TutorProfile.class))).thenReturn(profile);
        when(repository.findAll()).thenReturn(List.of(profile));
        when(repository.findById(1L)).thenReturn(Optional.of(profile));

        TutorProfileResponse created = service.create(new TutorProfileCreateRequest(
                "Asha Rao", "asha@example.test", "Teaches Java", Set.of("Java")));

        assertEquals(1L, created.id());
        assertEquals(List.of(created), service.findAll());
        assertEquals(created, service.findById(1L));
    }

    @Test
    void replaceAndPatchPreserveIdAndPatchOneField() {
        TutorProfile profile = profile(7L, "Old Name", "old@example.test", "Old bio", "java");
        when(repository.findById(7L)).thenReturn(Optional.of(profile));
        when(repository.findByEmailIgnoreCase("new@example.test")).thenReturn(Optional.empty());
        when(repository.save(any(TutorProfile.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TutorProfileResponse replaced = service.replace(7L, new TutorProfileReplaceRequest(
                "New Name", "new@example.test", "New bio", Set.of("python")));
        assertEquals(7L, replaced.id());
        assertEquals("python", replaced.tags().iterator().next());

        TutorProfileResponse patched = service.patch(7L,
                new TutorProfilePatchRequest("Patched Name", null, null, null));
        assertEquals("Patched Name", patched.name());
        assertEquals("New bio", patched.bio());
        assertEquals(Set.of("python"), patched.tags());
    }

    @Test
    void mixedCaseTagSearchUsesRepositoryAndReturnsEmptyArray() {
        TutorProfile profile = profile(1L, "Asha", "asha@example.test", "Bio", "java");
        when(repository.findDistinctByTag("JaVa")).thenReturn(List.of(profile));

        assertEquals(1, service.searchByTag("JaVa").size());
        when(repository.findDistinctByTag("unknown")).thenReturn(List.of());
        assertTrue(service.searchByTag("unknown").isEmpty());
    }

    @Test
    void duplicateEmailAndMissingProfileAreRejected() {
        TutorProfile existing = profile(1L, "Asha", "asha@example.test", "Bio", "java");
        when(repository.findByEmailIgnoreCase("asha@example.test")).thenReturn(Optional.of(existing));
        assertThrows(DuplicateEmailException.class, () -> service.create(new TutorProfileCreateRequest(
                "Other", "asha@example.test", "Bio", Set.of("java"))));

        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
    }

    private TutorProfile profile(Long id, String name, String email, String bio, String tag) {
        TutorProfile profile = new TutorProfile();
        profile.setId(id);
        profile.setName(name);
        profile.setEmail(email);
        profile.setBio(bio);
        profile.setTags(Set.of(tag));
        return profile;
    }
}
