package edu.sst.volunteershifthub.dto;
import java.util.Set;
public record OrganizerProfileResponse(Long id, String organizationName, String contactEmail, String mission, Set<String> causes) {}
