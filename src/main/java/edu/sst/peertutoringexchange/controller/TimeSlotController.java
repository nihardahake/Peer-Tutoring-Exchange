package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.TimeSlotCreateRequest;
import edu.sst.peertutoringexchange.dto.TimeSlotResponse;
import edu.sst.peertutoringexchange.service.TimeSlotService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TimeSlotController {
    private final TimeSlotService slots;

    public TimeSlotController(TimeSlotService slots) {
        this.slots = slots;
    }

    @PostMapping("/slots")
    public ResponseEntity<TimeSlotResponse> create(@Valid @RequestBody TimeSlotCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(slots.create(request));
    }

    @GetMapping("/slots/me")
    public List<TimeSlotResponse> findMySlots() {
        return slots.findMySlots();
    }

    @GetMapping("/profiles/{profileId}/slots")
    public List<TimeSlotResponse> findAvailable(@PathVariable Long profileId) {
        return slots.findAvailableForProfile(profileId);
    }

    @PutMapping("/slots/{slotId}")
    public TimeSlotResponse update(@PathVariable Long slotId,
                                   @Valid @RequestBody TimeSlotCreateRequest request) {
        return slots.update(slotId, request);
    }

    @DeleteMapping("/slots/{slotId}")
    public ResponseEntity<Void> cancel(@PathVariable Long slotId) {
        slots.cancel(slotId);
        return ResponseEntity.noContent().build();
    }
}
