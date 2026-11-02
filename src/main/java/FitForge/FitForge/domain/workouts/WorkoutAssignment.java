package FitForge.FitForge.domain.workouts;

import FitForge.FitForge.domain.people.Coach;
import FitForge.FitForge.domain.people.IndividualUser;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@NoArgsConstructor
public class WorkoutAssignment {
    private Long id;
    private Workout workout;
    private IndividualUser client;
    private Coach assignedBy;
    private LocalDate assignedOn;
    private LocalDate dueDate;
    private boolean completed;

    public WorkoutAssignment(Workout workout, IndividualUser client, Coach assignedBy, LocalDate dueDate) {
        setWorkout(workout);
        setAssignedBy(assignedBy);
        setClient(client);
        setDueDate(dueDate);
        this.assignedOn = LocalDate.now();
        this.completed = false;
    }

    public void setWorkout(Workout workout) {
        if (workout == null) {
            throw new IllegalArgumentException("Assignment must reference a workout");
        }
        this.workout = workout;
    }

    public void setAssignedBy(Coach assignedBy) {
        if (assignedBy == null) {
            throw new IllegalArgumentException("Assignment must have a coach");
        }
        this.assignedBy = assignedBy;
    }

    public void setClient(IndividualUser client) {
        if (client == null) {
            throw new IllegalArgumentException("Assignment must have a client");
        }
        if (assignedBy == null) {
            throw new IllegalStateException("Coach must be set before the client");
        }
        if (!assignedBy.getClients().contains(client)) {
            throw new IllegalArgumentException("A coach can only assign workouts to their own clients");
        }
        this.client = client;
    }

    public void setDueDate(LocalDate dueDate) {
        if (dueDate != null && dueDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Due date cannot be in the past");
        }
        this.dueDate = dueDate;
    }

    public void markCompleted() {
        if (completed) {
            throw new IllegalStateException("Assignment is already completed");
        }
        this.completed = true;
    }

    public boolean isOverdue() {
        return !completed && dueDate != null && dueDate.isBefore(LocalDate.now());
    }
}
