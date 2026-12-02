package com.fitforge.domain.workouts;

import com.fitforge.domain.people.Coach;
import com.fitforge.domain.people.IndividualUser;
import com.fitforge.domain.people.Person;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@NoArgsConstructor
public class WorkoutAssignment {
    private Long id;
    private Workout workout;
    private Person client;
    private Person assignedBy;
    private LocalDate assignedOn;
    private LocalDate dueDate;
    private boolean completed;

    public WorkoutAssignment(Workout workout, Person client, Person assignedBy, LocalDate dueDate) {
        setWorkout(workout);
        setAssignedBy(assignedBy);
        setClient(client);
        setDueDate(dueDate);
        this.assignedOn = LocalDate.now();
        this.completed = false;
    }

    public WorkoutAssignment(Long id, Workout workout, Person client, Person assignedBy,
                             LocalDate assignedOn, LocalDate dueDate, boolean completed) {
        this.id = id;
        this.workout = workout;
        this.client = client;
        this.assignedBy = assignedBy;
        this.assignedOn = assignedOn;
        this.dueDate = dueDate;
        this.completed = completed;
    }

    public void setWorkout(Workout workout) {
        if (workout == null) {
            throw new IllegalArgumentException("Assignment must reference a workout");
        }
        this.workout = workout;
    }

    public void setAssignedBy(Person assignedBy) {
        if (assignedBy == null) {
            throw new IllegalArgumentException("Assignment must have a coach");
        }
        if (assignedBy.coach().isEmpty()) {
            throw new IllegalArgumentException("Only a coach can assign a workout");
        }
        this.assignedBy = assignedBy;
    }

    public void setClient(Person client) {
        if (client == null) {
            throw new IllegalArgumentException("Assignment must have a client");
        }
        if (assignedBy == null) {
            throw new IllegalStateException("Coach must be set before the client");
        }

        Coach coach = assignedBy.coach()
                .orElseThrow(() -> new IllegalArgumentException("Only a coach can assign a workout"));
        IndividualUser individualUser = client.individualUser()
                .orElseThrow(() -> new IllegalArgumentException(
                        "A workout can only be assigned to an individual user"));

        if (!coach.coaches(individualUser)) {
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
