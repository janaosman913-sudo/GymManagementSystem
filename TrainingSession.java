
package training;

import java.time.LocalDate;
import java.time.LocalTime;
import model.Member;
import model.Trainer;

public class TrainingSession {

    private int id;
    private Member member;
    private Trainer trainer;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private String status;

    // Constructor
    public TrainingSession(int id, Member member,
                           Trainer trainer, LocalDate date,
                           LocalTime startTime, LocalTime endTime) {

        this.id = id;
        this.member = member;
        this.trainer = trainer;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = "BOOKED";
    }

    // Getters
    public int getId() {
        return id;
    }

    public Member getMember() {
        return member;
    }

    public Trainer getTrainer() {
        return trainer;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public String getStatus() {
        return status;
    }

    // Update session details
    public void updateSession(LocalDate date,
                              LocalTime startTime,
                              LocalTime endTime) {

        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    // Cancel session
    public void cancelSession() {
        this.status = "CANCELLED";
    }
}
