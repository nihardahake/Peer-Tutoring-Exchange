package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TimeSlotCreateRequest;
import edu.sst.peertutoringexchange.dto.TimeSlotResponse;
import edu.sst.peertutoringexchange.entity.Account;
import edu.sst.peertutoringexchange.entity.AccountRole;
import edu.sst.peertutoringexchange.entity.TimeSlot;
import edu.sst.peertutoringexchange.entity.TimeSlotStatus;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.exception.ForbiddenException;
import edu.sst.peertutoringexchange.exception.ConflictException;
import edu.sst.peertutoringexchange.exception.InvalidRequestException;
import edu.sst.peertutoringexchange.exception.ResourceNotFoundException;
import edu.sst.peertutoringexchange.repository.TimeSlotRepository;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TimeSlotService {
    private final TimeSlotRepository slots;
    private final TutorProfileRepository profiles;
    private final CurrentAccountService currentAccounts;

    public TimeSlotService(TimeSlotRepository slots, TutorProfileRepository profiles,
                           CurrentAccountService currentAccounts) {
        this.slots = slots;
        this.profiles = profiles;
        this.currentAccounts = currentAccounts;
    }

    @Transactional
    public TimeSlotResponse create(TimeSlotCreateRequest request) {
        Account tutor = requireTutor();
        TutorProfile profile = profiles.findByAccount_Id(tutor.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Tutor profile not found"));
        validateTimes(request.startTime(), request.endTime());
        if (!slots.findOverlapping(profile.getId(), request.startTime(), request.endTime()).isEmpty()) {
            throw new ConflictException("This time slot overlaps an existing slot");
        }
        TimeSlot slot = new TimeSlot();
        slot.setTutorProfile(profile);
        slot.setStartTime(request.startTime());
        slot.setEndTime(request.endTime());
        slot.setStatus(TimeSlotStatus.AVAILABLE);
        return toResponse(slots.save(slot));
    }

    @Transactional(readOnly = true)
    public List<TimeSlotResponse> findMySlots() {
        Account tutor = requireTutor();
        TutorProfile profile = profiles.findByAccount_Id(tutor.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Tutor profile not found"));
        return slots.findByTutorProfile_Id(profile.getId()).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<TimeSlotResponse> findAvailableForProfile(Long profileId) {
        if (!profiles.existsById(profileId)) throw new ResourceNotFoundException("Tutor profile not found");
        return slots.findByStatusAndStartTimeAfter(TimeSlotStatus.AVAILABLE, LocalDateTime.now())
                .stream().filter(slot -> slot.getTutorProfile().getId().equals(profileId))
                .map(this::toResponse).toList();
    }

    @Transactional
    public TimeSlotResponse update(Long slotId, TimeSlotCreateRequest request) {
        TimeSlot slot = requireOwnedSlot(slotId);
        if (slot.getStatus() == TimeSlotStatus.BOOKED) {
            throw new ConflictException("A booked slot cannot be changed");
        }
        validateTimes(request.startTime(), request.endTime());
        var overlaps = slots.findOverlapping(slot.getTutorProfile().getId(), request.startTime(), request.endTime());
        if (overlaps.stream().anyMatch(existing -> !existing.getId().equals(slotId))) {
            throw new ConflictException("This time slot overlaps an existing slot");
        }
        slot.setStartTime(request.startTime());
        slot.setEndTime(request.endTime());
        return toResponse(slots.save(slot));
    }

    @Transactional
    public void cancel(Long slotId) {
        TimeSlot slot = requireOwnedSlot(slotId);
        if (slot.getStatus() == TimeSlotStatus.BOOKED) {
            throw new ConflictException("A booked slot cannot be freely cancelled");
        }
        slots.delete(slot);
    }

    private TimeSlot requireOwnedSlot(Long slotId) {
        Account tutor = requireTutor();
        TimeSlot slot = slots.findById(slotId)
                .orElseThrow(() -> new ResourceNotFoundException("Time slot not found"));
        Long ownerId = slot.getTutorProfile().getAccount() == null ? null : slot.getTutorProfile().getAccount().getId();
        if (!tutor.getId().equals(ownerId)) throw new ForbiddenException("You may manage only your own slots");
        return slot;
    }

    private Account requireTutor() {
        Account account = currentAccounts.requireCurrentAccount();
        if (account.getRole() != AccountRole.TUTOR) throw new ForbiddenException("Tutor role required");
        return account;
    }

    private void validateTimes(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) throw new InvalidRequestException("Start and end times are required");
        if (!start.isAfter(LocalDateTime.now())) throw new InvalidRequestException("Start time must be in the future");
        if (!end.isAfter(start)) throw new InvalidRequestException("End time must be after start time");
    }

    private TimeSlotResponse toResponse(TimeSlot slot) {
        return new TimeSlotResponse(slot.getId(), slot.getTutorProfile().getId(),
                slot.getStartTime(), slot.getEndTime(), slot.getStatus(), slot.getCreatedAt());
    }
}
