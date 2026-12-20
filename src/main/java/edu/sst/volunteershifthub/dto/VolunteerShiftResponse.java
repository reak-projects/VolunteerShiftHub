package edu.sst.volunteershifthub.dto;
import java.util.Set;
public record VolunteerShiftResponse(Long id, String title, String description, Set<String> causeTags, Long ownerId) {}
