package edu.sst.volunteershifthub.dto;
import jakarta.validation.constraints.*; import java.util.Set;
public record OrganizerProfileReplaceRequest(@NotBlank String organizationName, @NotBlank @Email String contactEmail, @NotBlank String mission, @NotEmpty Set<@NotBlank String> causes) {}
