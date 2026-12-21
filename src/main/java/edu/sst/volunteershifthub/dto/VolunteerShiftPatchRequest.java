package edu.sst.volunteershifthub.dto;
import jakarta.validation.constraints.NotBlank;
import java.util.Set;
public record VolunteerShiftPatchRequest(String title, String description, Set<@NotBlank String> causeTags, Long ownerId) {}
