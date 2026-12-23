package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.SessionRequestCreateRequest;
import edu.sst.peertutoringexchange.dto.SessionRequestResponse;
import edu.sst.peertutoringexchange.service.SessionRequestService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sessions")
public class SessionRequestController {
    private final SessionRequestService sessions;

    public SessionRequestController(SessionRequestService sessions) {
        this.sessions = sessions;
    }

    @PostMapping
    public ResponseEntity<SessionRequestResponse> create(@Valid @RequestBody SessionRequestCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(sessions.create(request));
    }

    @GetMapping("/me")
    public List<SessionRequestResponse> findMyRequests() {
        return sessions.findMyRequests();
    }

    @GetMapping("/me/{id}")
    public SessionRequestResponse findMyRequest(@PathVariable Long id) {
        return sessions.findMyRequest(id);
    }

    @GetMapping("/pending")
    public List<SessionRequestResponse> findPendingForTutor() {
        return sessions.findPendingForTutor();
    }

    @PostMapping("/{id}/confirm")
    public SessionRequestResponse confirm(@PathVariable Long id) {
        return sessions.confirm(id);
    }

    @PostMapping("/{id}/decline")
    public SessionRequestResponse decline(@PathVariable Long id) {
        return sessions.decline(id);
    }

    @PostMapping("/{id}/cancel")
    public SessionRequestResponse cancel(@PathVariable Long id) {
        return sessions.cancel(id);
    }

    @PostMapping("/{id}/complete")
    public SessionRequestResponse complete(@PathVariable Long id) {
        return sessions.complete(id);
    }
}
