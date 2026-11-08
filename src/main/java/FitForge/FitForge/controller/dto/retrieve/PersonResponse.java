package FitForge.FitForge.controller.dto.retrieve;

public record PersonResponse (
    Long id,
    String firstName,
    String lastName,
    String email
) {}
