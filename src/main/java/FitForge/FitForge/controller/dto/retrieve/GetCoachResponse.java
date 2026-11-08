package FitForge.FitForge.controller.dto.retrieve;

import java.util.List;

public record GetCoachResponse(
        PersonResponse person,
        List<PersonResponse> clients
) {}
