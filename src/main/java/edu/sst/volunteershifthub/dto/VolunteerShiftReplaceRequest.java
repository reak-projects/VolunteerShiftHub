package edu.sst.volunteershifthub.dto;
import jakarta.validation.constraints.*; import java.util.Set;
public record VolunteerShiftReplaceRequest(@NotBlank String title, @NotBlank String description, @NotEmpty Set<@NotBlank String> causeTags, @NotNull Long ownerId) {}
