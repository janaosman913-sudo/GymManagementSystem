
package training;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

import model.Member;
import model.Trainer;

public class ScheduleService {

    private ArrayList<TrainingSession> sessions;

    // Constructor
    public ScheduleService() {
        sessions = new ArrayList<>();
    }

    // Check whether a trainer is available
    public boolean isTrainerAvailable(
            Trainer trainer,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime,
            int excludedSessionId) {

        for (TrainingSession session : sessions) {

            if (session.getId() == excludedSessionId) {
                continue;
            }

            if (session.getTrainer().getId() == trainer.getId()
                    && session.getDate().equals(date)
                    && !session.getStatus().equals("CANCELLED")) {

                boolean overlaps =
                    startTime.isBefore(session.getEndTime())
                    && endTime.isAfter(session.getStartTime());

                if (overlaps) {
                    return false;
                }
            }
        }

        return true;
    }

    // Book a new session
    public boolean bookSession(
            int id,
            Member member,
            Trainer trainer,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime) {

        if (startTime == null || endTime == null
                || date == null || trainer == null || member == null) {
            return false;
        }

        if (!startTime.isBefore(endTime)) {
            return false;
        }

        if (!date.isAfter(LocalDate.now())) {
            return false;
        }

        if (!isTrainerAvailable(
                trainer, date, startTime, endTime, -1)) {

            System.out.println("Trainer is not available!");
            return false;
        }

        TrainingSession session = new TrainingSession(
            id, member, trainer, date, startTime, endTime
        );

        sessions.add(session);

        System.out.println("Session booked successfully!");
        return true;
    }

    // Cancel a session
    public boolean cancelSession(int sessionId) {

        for (TrainingSession session : sessions) {

            if (session.getId() == sessionId
                    && session.getStatus().equals("BOOKED")) {

                session.cancelSession();
                return true;
            }
        }

        return false;
    }

    // Modify an existing session
    public boolean updateSession(
            int sessionId,
            LocalDate newDate,
            LocalTime newStart,
            LocalTime newEnd) {

        if (newDate == null || newStart == null || newEnd == null
                || !newStart.isBefore(newEnd)
                || !newDate.isAfter(LocalDate.now())) {
            return false;
        }

        for (TrainingSession session : sessions) {

            if (session.getId() == sessionId
                    && session.getStatus().equals("BOOKED")) {

                if (!isTrainerAvailable(
                        session.getTrainer(),
                        newDate,
                        newStart,
                        newEnd,
                        sessionId)) {

                    return false;
                }

                session.updateSession(newDate, newStart, newEnd);
                return true;
            }
        }

        return false;
    }

    // Get all sessions
    public ArrayList<TrainingSession> getAllSessions() {
        return new ArrayList<>(sessions);
    }
}
