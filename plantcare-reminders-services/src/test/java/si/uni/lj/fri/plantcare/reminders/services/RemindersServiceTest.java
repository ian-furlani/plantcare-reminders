package si.uni.lj.fri.plantcare.reminders.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.notNull;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import si.uni.lj.fri.plantcare.reminders.persistence.ReminderDao;
import si.uni.lj.fri.plantcare.reminders.persistence.Reminder;
import si.uni.lj.fri.plantcare.reminders.persistence.ReminderStatus;

import java.util.UUID;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.NoSuchElementException;

@ExtendWith(MockitoExtension.class)
public class RemindersServiceTest {

    @Mock
    ReminderDao reminderDao;

    @InjectMocks
    RemindersService service;

    private final UUID testId = UUID.randomUUID();
    private final UUID testUserId = UUID.randomUUID();
    private final UUID testPlantOwnershipId = UUID.randomUUID();
    private final String testHeader = "Water your monstera.";
    private final String testBody = null;
    private final ReminderStatus testStatus = ReminderStatus.IN_PROGRESS;
    private final OffsetDateTime testCreatedAt = OffsetDateTime.now();
    private final OffsetDateTime testValidUntil = OffsetDateTime.now().plusDays(1);
    private final OffsetDateTime testResolvedAt = null;
    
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
            testResolvedAt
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
            testNewResolvedAt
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
        when(reminderDao.getReminder(testId))
            .thenReturn(Optional.of(testReminder));

        Reminder reminder = service.getReminder(testId);
        
        assertEquals(testReminder, reminder);
    }

    @Test
    void testUpdateReminderStatus() {
        when(reminderDao.updateReminderStatus(eq(testId), eq(testNewStatus), notNull()))
            .thenReturn(Optional.of(testCompletedReminder));
        when(reminderDao.getReminder(testId))
            .thenReturn(Optional.of(testReminder));

        Reminder reminder = service.updateReminderStatus(testId, testNewStatus);

        assertEquals(testCompletedReminder, reminder);
    }

    @Test
    void testGetReminderNotFound() {
        when(reminderDao.getReminder(testId))
            .thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> service.getReminder(testId));
    }

    @Test
    void testUpdateReminderStatusAlreadyResolved() {
        when(reminderDao.getReminder(testId))
            .thenReturn(Optional.of(testCompletedReminder));
    
        assertThrows(IllegalStateException.class, () -> service.updateReminderStatus(testId, testNewStatus));

        verify(reminderDao, never()).updateReminderStatus(any(), any(), any());
    }
}
