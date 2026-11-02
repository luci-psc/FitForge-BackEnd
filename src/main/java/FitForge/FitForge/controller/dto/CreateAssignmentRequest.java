package FitForge.FitForge.controller.dto;

import FitForge.FitForge.domain.people.Coach;
import FitForge.FitForge.domain.people.IndividualUser;
import FitForge.FitForge.domain.workouts.Workout;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class CreateAssignmentRequest {
    private Long id;
    private Workout workout;
    private IndividualUser client;
    private Coach assignedBy;
    private LocalDate assignedOn;
    private LocalDate dueDate;
    private boolean completed;
}
