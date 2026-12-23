package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.SessionRequestCreateRequest;
import edu.sst.peertutoringexchange.dto.SessionRequestResponse;
import edu.sst.peertutoringexchange.entity.*;
import edu.sst.peertutoringexchange.exception.*;
import edu.sst.peertutoringexchange.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class SessionRequestService {
    private final SessionRequestRepository requests;
    private final TimeSlotRepository slots;
    private final NotificationRepository notifications;
    private final TutorProfileRepository profiles;
    private final CurrentAccountService currentAccounts;

    public SessionRequestService(SessionRequestRepository requests, TimeSlotRepository slots,
                                 NotificationRepository notifications, TutorProfileRepository profiles,
                                 CurrentAccountService currentAccounts) {
        this.requests = requests;
        this.slots = slots;
        this.notifications = notifications;
        this.profiles = profiles;
        this.currentAccounts = currentAccounts;
    }

    @Transactional
    public SessionRequestResponse create(SessionRequestCreateRequest input) {
        Account learner = requireLearner();
        TimeSlot slot = slots.findByIdForUpdate(input.timeSlotId())
                .orElseThrow(() -> new ResourceNotFoundException("Time slot not found"));
        if (slot.getStatus() != TimeSlotStatus.AVAILABLE) throw new ConflictException("Time slot is not available");
        if (slot.getStartTime().isBefore(LocalDateTime.now())) throw new InvalidRequestException("Slot must be in the future");
        if (!requests.findConfirmedOverlaps(learner.getId(), slot.getStartTime(), slot.getEndTime()).isEmpty()) {
            throw new ConflictException("You already have a confirmed overlapping session");
        }
        SessionRequest request = new SessionRequest();
        request.setLearner(learner);
        request.setTimeSlot(slot);
        request.setTopic(input.topic());
        request.setStatus(SessionStatus.PENDING);
        return toResponse(requests.save(request));
    }

    @Transactional(readOnly = true)
    public List<SessionRequestResponse> findMyRequests() {
        Account learner = requireLearner();
        return requests.findByLearner_Id(learner.getId()).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public SessionRequestResponse findMyRequest(Long id) {
        Account learner = requireLearner();
        SessionRequest request = requests.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Session request not found"));
        if (!request.getLearner().getId().equals(learner.getId())) {
            throw new ForbiddenException("You may view only your own requests");
        }
        return toResponse(request);
    }

    @Transactional(readOnly = true)
    public List<SessionRequestResponse> findPendingForTutor() {
        Account tutor = requireTutor();
        TutorProfile profile = profiles.findByAccount_Id(tutor.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Tutor profile not found"));
        return requests.findByTimeSlot_TutorProfile_IdAndStatus(profile.getId(), SessionStatus.PENDING)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public SessionRequestResponse confirm(Long id) {
        Account tutor = requireTutor();
        SessionRequest request = requests.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Session request not found"));
        TimeSlot slot = slots.findByIdForUpdate(request.getTimeSlot().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Time slot not found"));
        requireTutorOwnsSlot(tutor, slot);
        if (request.getStatus() != SessionStatus.PENDING) {
            throw new ConflictException("Only pending requests can be confirmed");
        }
        if (slot.getStatus() != TimeSlotStatus.AVAILABLE) {
            throw new ConflictException("Time slot has already been confirmed for another learner");
        }
        if (!requests.findConfirmedOverlaps(request.getLearner().getId(),
                slot.getStartTime(), slot.getEndTime()).isEmpty()) {
            throw new ConflictException("Learner already has a confirmed overlapping session");
        }

        request.setStatus(SessionStatus.CONFIRMED);
        request.setDecisionAt(Instant.now());
        slot.setStatus(TimeSlotStatus.BOOKED);
        requests.save(request);
        slots.save(slot);
        notify(request.getLearner(), "Your session request was confirmed", "REQUEST_CONFIRMED");
        return toResponse(request);
    }

    @Transactional
    public SessionRequestResponse decline(Long id) {
        Account tutor = requireTutor();
        SessionRequest request = requests.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Session request not found"));
        requireTutorOwnsSlot(tutor, request.getTimeSlot());
        if (request.getStatus() != SessionStatus.PENDING) {
            throw new ConflictException("Only pending requests can be declined");
        }
        request.setStatus(SessionStatus.DECLINED);
        request.setDecisionAt(Instant.now());
        notify(request.getLearner(), "Your session request was declined", "REQUEST_DECLINED");
        return toResponse(requests.save(request));
    }

    @Transactional
    public SessionRequestResponse cancel(Long id) {
        Account account = currentAccounts.requireCurrentAccount();
        SessionRequest request = requests.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Session request not found"));
        boolean learnerOwns = request.getLearner().getId().equals(account.getId());
        boolean tutorOwns = account.getRole() == AccountRole.TUTOR
                && request.getTimeSlot().getTutorProfile().getAccount() != null
                && request.getTimeSlot().getTutorProfile().getAccount().getId().equals(account.getId());
        if (!learnerOwns && !tutorOwns) throw new ForbiddenException("You cannot cancel this request");
        if (request.getStatus() != SessionStatus.PENDING && request.getStatus() != SessionStatus.CONFIRMED) {
            throw new ConflictException("This request cannot be cancelled");
        }
        if (request.getTimeSlot().getStartTime().isBefore(LocalDateTime.now())) {
            throw new InvalidRequestException("The session has already started");
        }
        request.setStatus(SessionStatus.CANCELLED);
        request.setDecisionAt(Instant.now());
        TimeSlot slot = slots.findByIdForUpdate(request.getTimeSlot().getId()).orElseThrow();
        slot.setStatus(TimeSlotStatus.AVAILABLE);
        slots.save(slot);
        notify(request.getLearner(), "A session booking was cancelled", "BOOKING_CANCELLED");
        notify(request.getTimeSlot().getTutorProfile().getAccount(),
                "A session booking was cancelled", "BOOKING_CANCELLED");
        return toResponse(requests.save(request));
    }

    @Transactional
    public SessionRequestResponse complete(Long id) {
        Account tutor = requireTutor();
        SessionRequest request = requests.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Session request not found"));
        requireTutorOwnsSlot(tutor, request.getTimeSlot());
        if (request.getStatus() != SessionStatus.CONFIRMED) {
            throw new ConflictException("Only confirmed requests can be completed");
        }
        if (request.getTimeSlot().getEndTime().isAfter(LocalDateTime.now())) {
            throw new InvalidRequestException("Session cannot be completed before it ends");
        }
        request.setStatus(SessionStatus.COMPLETED);
        request.setDecisionAt(Instant.now());
        notify(request.getLearner(), "Your session was completed", "SESSION_COMPLETED");
        return toResponse(requests.save(request));
    }

    private void requireTutorOwnsSlot(Account tutor, TimeSlot slot) {
        Account owner = slot.getTutorProfile().getAccount();
        if (owner == null || !owner.getId().equals(tutor.getId())) {
            throw new ForbiddenException("You may decide only requests for your own slots");
        }
    }

    private Account requireLearner() {
        Account account = currentAccounts.requireCurrentAccount();
        if (account.getRole() != AccountRole.LEARNER) throw new ForbiddenException("Learner role required");
        return account;
    }

    private Account requireTutor() {
        Account account = currentAccounts.requireCurrentAccount();
        if (account.getRole() != AccountRole.TUTOR) throw new ForbiddenException("Tutor role required");
        return account;
    }

    private void notify(Account recipient, String message, String type) {
        if (recipient == null) return;
        Notification notification = new Notification();
        notification.setRecipient(recipient);
        notification.setMessage(message);
        notification.setType(type);
        notifications.save(notification);
    }

    private SessionRequestResponse toResponse(SessionRequest request) {
        return new SessionRequestResponse(request.getId(), request.getLearner().getId(),
                request.getTimeSlot().getId(), request.getTopic(), request.getStatus(),
                request.getCreatedAt(), request.getDecisionAt());
    }
}
