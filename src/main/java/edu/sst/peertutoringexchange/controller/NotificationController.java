package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.NotificationResponse;
import edu.sst.peertutoringexchange.service.NotificationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notifications;

    public NotificationController(NotificationService notifications) {
        this.notifications = notifications;
    }

    @GetMapping
    public List<NotificationResponse> findMine() {
        return notifications.findMine();
    }

    @PatchMapping("/{id}/read")
    public NotificationResponse markRead(@PathVariable Long id) {
        return notifications.markRead(id);
    }
}
