package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.exception.ResourceNotFoundException;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TutoringOfferServiceTest {
    private TutoringOfferRepository offerRepository;
    private TutorProfileRepository profileRepository;
    private TutoringOfferService service;
    private TutorProfile owner;

    @BeforeEach
    void setUp() {
        offerRepository = mock(TutoringOfferRepository.class);
        profileRepository = mock(TutorProfileRepository.class);
        service = new TutoringOfferService(offerRepository, profileRepository);
        owner = new TutorProfile();
        owner.setId(1L);
        owner.setName("Asha");
        owner.setEmail("asha@example.test");
        owner.setTags(Set.of("java"));
    }

    @Test
    void createListRetrieveAndSearchOffer() {
        TutoringOffer offer = offer(10L, "Java collections", "Lists and maps", "collections", owner);
        when(profileRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(offerRepository.save(any(TutoringOffer.class))).thenReturn(offer);
        when(offerRepository.findAll()).thenReturn(List.of(offer));
        when(offerRepository.findById(10L)).thenReturn(Optional.of(offer));
        when(offerRepository.findDistinctByTag("COLLECTIONS")).thenReturn(List.of(offer));

        TutoringOfferResponse created = service.create(new TutoringOfferCreateRequest(
                "Java collections", "Lists and maps", Set.of("COLLECTIONS"), 1L));
        assertEquals(10L, created.id());
        assertEquals(1L, created.ownerId());
        assertEquals(List.of(created), service.findAll());
        assertEquals(created, service.findById(10L));
        assertEquals(1, service.searchByTag("COLLECTIONS").size());

        when(offerRepository.findDistinctByTag("none")).thenReturn(List.of());
        assertTrue(service.searchByTag("none").isEmpty());
    }

    @Test
    void replaceAndPatchOneFieldWithoutDeletingOthers() {
        TutoringOffer offer = offer(10L, "Old", "Old description", "java", owner);
        when(offerRepository.findById(10L)).thenReturn(Optional.of(offer));
        when(profileRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(offerRepository.save(any(TutoringOffer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TutoringOfferResponse replaced = service.replace(10L,
                new TutoringOfferReplaceRequest("New", "New description", Set.of("python"), 1L));
        assertEquals(10L, replaced.id());

        TutoringOfferResponse patched = service.patch(10L,
                new TutoringOfferPatchRequest("Patched", null, null, null));
        assertEquals("Patched", patched.title());
        assertEquals("New description", patched.description());
        assertEquals(Set.of("python"), patched.tags());
    }

    @Test
    void nonexistentOwnerAndMissingOfferAreRejected() {
        when(profileRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.create(
                new TutoringOfferCreateRequest("Title", "Description", Set.of("java"), 99L)));

        when(offerRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
    }

    @Test
    void findsOffersByOwnerAndRequiresOwnerToExist() {
        TutoringOffer offer = offer(10L, "Java", "Practice", "collections", owner);
        when(profileRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(offerRepository.findByOwner_Id(1L)).thenReturn(List.of(offer));

        assertEquals(1, service.findByOwnerId(1L).size());
        when(profileRepository.findById(2L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findByOwnerId(2L));
    }

    private TutoringOffer offer(Long id, String title, String description, String tag, TutorProfile owner) {
        TutoringOffer offer = new TutoringOffer();
        offer.setId(id);
        offer.setTitle(title);
        offer.setDescription(description);
        offer.setTags(Set.of(tag));
        offer.setOwner(owner);
        return offer;
    }
}
