package edu.sst.volunteershifthub.dto;
import java.util.Set;
public record OrganizerProfilePatchRequest(String organizationName, String contactEmail, String mission, Set<String> causes) {}
