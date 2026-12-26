package si.uni.lj.fri.plantcare.reminders.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.notNull;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import si.uni.lj.fri.plantcare.reminders.persistence.ReminderDao;
import si.uni.lj.fri.plantcare.reminders.persistence.Reminder;
import si.uni.lj.fri.plantcare.reminders.persistence.ReminderStatus;
import si.uni.lj.fri.plantcare.reminders.services.exceptions.NoSuchReminderException;
import si.uni.lj.fri.plantcare.reminders.services.exceptions.StatusAlreadyChangedException;

import java.util.UUID;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class RemindersServiceTest {

    @Mock
    ReminderDao reminderDao;

    @InjectMocks
    RemindersService service;

    private final UUID testId = UUID.randomUUID();
    private final UUID testUserId = UUID.randomUUID();
    private final UUID testPlantOwnershipId = UUID.randomUUID();
    private final String testHeader = "Water your monstera. ";
    private final String testBody = "It is time to water your monstera. It has been ? days without water. ";
    private final ReminderStatus testStatus = ReminderStatus.IN_PROGRESS;
    private final OffsetDateTime testCreatedAt = OffsetDateTime.now();
    private final OffsetDateTime testValidUntil = OffsetDateTime.now().plusDays(1);
    private final OffsetDateTime testResolvedAt = null;
    private final String testUserEmail = "test@test";
    private final OffsetDateTime testEmailedAt = OffsetDateTime.now().minusHours(1);
    
    private final ReminderStatus testNewStatus = ReminderStatus.COMPLETED;
    private final OffsetDateTime testNewResolvedAt = OffsetDateTime.now().plusHours(1);

    Reminder testReminder = new Reminder(
            testId,
            testUserId,
            testPlantOwnershipId, 
            testHeader, 
            testBody,
            testStatus, 
            testCreatedAt,
            testValidUntil,
            testResolvedAt,
            testUserEmail,
            testEmailedAt
            );
    Reminder testCompletedReminder = new Reminder(
            testId,
            testUserId,
            testPlantOwnershipId, 
            testHeader, 
            testBody,
            testNewStatus, 
            testCreatedAt,
            testValidUntil,
            testNewResolvedAt,
            testUserEmail,
            testEmailedAt
            );
    Reminder testExpiredReminder = new Reminder(
            testId,
            testUserId, 
            testPlantOwnershipId,
            testHeader, 
            testBody, 
            ReminderStatus.IN_PROGRESS,
            testCreatedAt, 
            OffsetDateTime.now().minusHours(1),
            testResolvedAt,
            testUserEmail,
            testEmailedAt
            );
    @Test
    void testListReminders() {
        when(reminderDao.listReminders(testUserId, testPlantOwnershipId, testStatus))
                .thenReturn(List.of(testReminder));

        List<Reminder> allReminders = service.listReminders(testUserId, testPlantOwnershipId, testStatus);

        assertEquals(List.of(testReminder), allReminders);
        assertEquals(1, allReminders.size());
    }

    @Test 
    void testGetReminder() {
        when(reminderDao.getReminder(testId, testUserId))
            .thenReturn(Optional.of(testReminder));

        Reminder reminder = service.getReminder(testId, testUserId);
        
        assertEquals(testReminder, reminder);
    }

    @Test
    void testUpdateReminderStatus() {
        when(reminderDao.updateReminderStatus(eq(testId), eq(testUserId), eq(testNewStatus), notNull()))
            .thenReturn(Optional.of(testCompletedReminder));
        when(reminderDao.getReminder(testId, testUserId))
            .thenReturn(Optional.of(testReminder));

        Reminder reminder = service.updateReminderStatus(testId, testUserId, testNewStatus);

        assertEquals(testCompletedReminder, reminder);
    }

    @Test
    void testUpdateReminderStatusExpired() {
        when(reminderDao.getReminder(testId, testUserId))
            .thenReturn(Optional.of(testExpiredReminder));

        assertThrows(StatusAlreadyChangedException.class, () -> service.updateReminderStatus(testId, testUserId, testNewStatus));

        verify(reminderDao, never()).updateReminderStatus(any(), any(), any(), any());
    }

    @Test
    void testGetReminderNotFound() {
        when(reminderDao.getReminder(testId, testUserId))
            .thenReturn(Optional.empty());

        assertThrows(NoSuchReminderException.class, () -> service.getReminder(testId, testUserId));
    }

    @Test
    void testUpdateReminderStatusAlreadyResolved() {
        when(reminderDao.getReminder(testId, testUserId))
            .thenReturn(Optional.of(testCompletedReminder));
    
        assertThrows(StatusAlreadyChangedException.class, () -> service.updateReminderStatus(testId, testUserId, testNewStatus));

        verify(reminderDao, never()).updateReminderStatus(any(), any(), any(), any());
    }

    @Test
    void testCreateReminder() {
        service.createReminder(testId, testUserId, testPlantOwnershipId, testHeader, testBody, testValidUntil, testUserEmail);
        
        ArgumentCaptor<Reminder> reminder = ArgumentCaptor.forClass(Reminder.class);
        verify(reminderDao).createReminder(reminder.capture());

        assertEquals(testId, reminder.getValue().id());
        assertEquals(testUserId, reminder.getValue().userId());
        assertEquals(testPlantOwnershipId, reminder.getValue().plantOwnershipId());
        assertEquals(testHeader, reminder.getValue().header());
        assertEquals(testBody, reminder.getValue().body());
        assertEquals(ReminderStatus.IN_PROGRESS, reminder.getValue().status());
        assertNotNull(reminder.getValue().createdAt());
        assertEquals(testValidUntil, reminder.getValue().validUntil());
        assertNull(reminder.getValue().resolvedAt());
        assertEquals(testUserEmail, reminder.getValue().userEmail());
        assertNull(reminder.getValue().emailedAt());
    }
}
