package edu.sst.volunteershifthub.dto;
import jakarta.validation.constraints.NotBlank;
import java.util.Set;
public record OrganizerProfilePatchRequest(String organizationName, String contactEmail, String mission, Set<@NotBlank String> causes) {}
