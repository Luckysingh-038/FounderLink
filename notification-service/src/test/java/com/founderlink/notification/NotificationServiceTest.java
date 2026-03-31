package com.founderlink.notification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.founderlink.notification.dto.NotificationResponse;
import com.founderlink.notification.entity.Notification;
import com.founderlink.notification.exception.ResourceNotFoundException;
import com.founderlink.notification.repository.NotificationRepository;
import com.founderlink.notification.service.NotificationService;

@ExtendWith(MockitoExtension.class)
public class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationService notificationService;

    private Notification notification;

    @BeforeEach
    public void setUp() {

        // Setup notification entity
        notification = new Notification();
        notification.setId(1L);
        notification.setEventType("STARTUP_CREATED");
        notification.setMessage("New startup created in EdTech");
        notification.setUserId(1L);
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());
    }

    // ─── GET ALL NOTIFICATIONS TESTS ───

    @Test
    public void testGetAllNotifications_Success() {
        when(notificationRepository.findAll())
            .thenReturn(Arrays.asList(notification));

        List<NotificationResponse> responses =
            notificationService.getAllNotifications();

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals("STARTUP_CREATED",
            responses.get(0).getEventType());
    }

    @Test
    public void testGetAllNotifications_EmptyList() {
        when(notificationRepository.findAll())
            .thenReturn(Arrays.asList());

        List<NotificationResponse> responses =
            notificationService.getAllNotifications();

        assertNotNull(responses);
        assertEquals(0, responses.size());
    }

    // ─── GET BY USER TESTS ───

    @Test
    public void testGetNotificationsByUser_Success() {
        when(notificationRepository.findByUserId(anyLong()))
            .thenReturn(Arrays.asList(notification));

        List<NotificationResponse> responses =
            notificationService.getNotificationsByUser(1L);

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals(1L, responses.get(0).getUserId());
    }

    @Test
    public void testGetNotificationsByUser_EmptyList() {
        when(notificationRepository.findByUserId(anyLong()))
            .thenReturn(Arrays.asList());

        List<NotificationResponse> responses =
            notificationService.getNotificationsByUser(999L);

        assertNotNull(responses);
        assertEquals(0, responses.size());
    }

    // ─── GET UNREAD TESTS ───

    @Test
    public void testGetUnreadNotifications_Success() {
        when(notificationRepository.findByUserIdAndIsRead(
            anyLong(), anyBoolean()))
            .thenReturn(Arrays.asList(notification));

        List<NotificationResponse> responses =
            notificationService.getUnreadNotifications(1L);

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals(false, responses.get(0).isRead());
    }

    // ─── MARK AS READ TESTS ───

    @Test
    public void testMarkAsRead_Success() {
        Notification readNotification = new Notification();
        readNotification.setId(1L);
        readNotification.setEventType("STARTUP_CREATED");
        readNotification.setMessage("New startup created");
        readNotification.setUserId(1L);
        readNotification.setRead(true);
        readNotification.setCreatedAt(LocalDateTime.now());

        when(notificationRepository.findById(anyLong()))
            .thenReturn(Optional.of(notification));
        when(notificationRepository.save(any(Notification.class)))
            .thenReturn(readNotification);

        NotificationResponse response =
            notificationService.markAsRead(1L);

        assertNotNull(response);
        assertEquals(true, response.isRead());
        verify(notificationRepository, times(1))
            .save(any(Notification.class));
    }

    @Test
    public void testMarkAsRead_NotFound() {
        when(notificationRepository.findById(anyLong()))
            .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            notificationService.markAsRead(999L);
        });
    }

    // ─── GET BY EVENT TYPE TESTS ───

    @Test
    public void testGetByEventType_Success() {
        when(notificationRepository.findByEventType(anyString()))
            .thenReturn(Arrays.asList(notification));

        List<NotificationResponse> responses =
            notificationService.getByEventType("STARTUP_CREATED");

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals("STARTUP_CREATED",
            responses.get(0).getEventType());
    }

    @Test
    public void testGetByEventType_EmptyList() {
        when(notificationRepository.findByEventType(anyString()))
            .thenReturn(Arrays.asList());

        List<NotificationResponse> responses =
            notificationService.getByEventType("UNKNOWN_EVENT");

        assertNotNull(responses);
        assertEquals(0, responses.size());
    }
}