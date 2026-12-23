package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.NotificationResponse;
import edu.sst.peertutoringexchange.entity.Account;
import edu.sst.peertutoringexchange.entity.Notification;
import edu.sst.peertutoringexchange.exception.ForbiddenException;
import edu.sst.peertutoringexchange.exception.ResourceNotFoundException;
import edu.sst.peertutoringexchange.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {
    private final NotificationRepository notifications;
    private final CurrentAccountService currentAccounts;

    public NotificationService(NotificationRepository notifications, CurrentAccountService currentAccounts) {
        this.notifications = notifications;
        this.currentAccounts = currentAccounts;
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> findMine() {
        Account account = currentAccounts.requireCurrentAccount();
        return notifications.findByRecipient_IdOrderByCreatedAtDesc(account.getId())
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public NotificationResponse markRead(Long id) {
        Account account = currentAccounts.requireCurrentAccount();
        Notification notification = notifications.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        if (!notification.getRecipient().getId().equals(account.getId())) {
            throw new ForbiddenException("You may modify only your own notifications");
        }
        notification.setRead(true);
        return toResponse(notifications.save(notification));
    }

    private NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(notification.getId(), notification.getMessage(),
                notification.getType(), notification.isRead(), notification.getCreatedAt());
    }
}
