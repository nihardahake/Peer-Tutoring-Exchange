package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.exception.InvalidRequestException;
import edu.sst.peertutoringexchange.exception.ResourceNotFoundException;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TutoringOfferService {
    private final TutoringOfferRepository offerRepository;
    private final TutorProfileRepository profileRepository;

    public TutoringOfferService(TutoringOfferRepository offerRepository,
                                TutorProfileRepository profileRepository) {
        this.offerRepository = offerRepository;
        this.profileRepository = profileRepository;
    }

    @Transactional
    public TutoringOfferResponse create(TutoringOfferCreateRequest request) {
        TutorProfile owner = requireOwner(request.ownerId());
        TutoringOffer offer = new TutoringOffer();
        offer.setTitle(request.title().trim());
        offer.setDescription(request.description().trim());
        offer.setTags(normalizeTags(request.tags()));
        offer.setOwner(owner);
        return toResponse(offerRepository.save(offer));
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> findAll() {
        return offerRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public TutoringOfferResponse findById(Long id) {
        return toResponse(requireOffer(id));
    }

    @Transactional
    public TutoringOfferResponse replace(Long id, TutoringOfferReplaceRequest request) {
        TutoringOffer offer = requireOffer(id);
        offer.setTitle(request.title().trim());
        offer.setDescription(request.description().trim());
        offer.setTags(normalizeTags(request.tags()));
        offer.setOwner(requireOwner(request.ownerId()));
        return toResponse(offerRepository.save(offer));
    }

    @Transactional
    public TutoringOfferResponse patch(Long id, TutoringOfferPatchRequest request) {
        TutoringOffer offer = requireOffer(id);
        if (request.title() != null) offer.setTitle(request.title().trim());
        if (request.description() != null) offer.setDescription(request.description().trim());
        if (request.tags() != null) offer.setTags(normalizeTags(request.tags()));
        if (request.ownerId() != null) offer.setOwner(requireOwner(request.ownerId()));
        return toResponse(offerRepository.save(offer));
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) throw new InvalidRequestException("tag is required");
        return offerRepository.findDistinctByTag(tag.trim()).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> findByOwnerId(Long ownerId) {
        requireOwner(ownerId);
        return offerRepository.findByOwner_Id(ownerId).stream().map(this::toResponse).toList();
    }

    private TutoringOffer requireOffer(Long id) {
        return offerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tutoring offer not found: " + id));
    }

    private TutorProfile requireOwner(Long ownerId) {
        if (ownerId == null) throw new InvalidRequestException("ownerId is required");
        return profileRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Tutor profile not found: " + ownerId));
    }

    private Set<String> normalizeTags(Set<String> tags) {
        if (tags == null) return Set.of();
        return tags.stream()
                .filter(tag -> tag != null && !tag.isBlank())
                .map(tag -> tag.trim().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
    }

    private TutoringOfferResponse toResponse(TutoringOffer offer) {
        TutorProfile owner = offer.getOwner();
        return new TutoringOfferResponse(offer.getId(), offer.getTitle(), offer.getDescription(),
                Set.copyOf(offer.getTags()), owner.getId(), owner.getName(), owner.getEmail());
    }
}
