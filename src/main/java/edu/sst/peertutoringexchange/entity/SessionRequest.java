package edu.sst.peertutoringexchange.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "session_requests")
public class SessionRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "learner_account_id", nullable = false)
    private Account learner;

    @ManyToOne(optional = false)
    @JoinColumn(name = "time_slot_id", nullable = false)
    private TimeSlot timeSlot;

    @Column(length = 1000)
    private String topic;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SessionStatus status = SessionStatus.PENDING;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    private Instant decisionAt;

    public SessionRequest() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Account getLearner() { return learner; }
    public void setLearner(Account learner) { this.learner = learner; }
    public TimeSlot getTimeSlot() { return timeSlot; }
    public void setTimeSlot(TimeSlot timeSlot) { this.timeSlot = timeSlot; }
    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }
    public SessionStatus getStatus() { return status; }
    public void setStatus(SessionStatus status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getDecisionAt() { return decisionAt; }
    public void setDecisionAt(Instant decisionAt) { this.decisionAt = decisionAt; }
}
