package edu.sst.volunteershifthub;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import edu.sst.volunteershifthub.repository.VolunteerShiftRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class VolunteerShiftHubIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OrganizerProfileRepository profiles;

    @Autowired
    private VolunteerShiftRepository shifts;

    @BeforeEach
    void clearDatabase() {
        shifts.deleteAll();
        profiles.deleteAll();
    }

    @Test
    void organizerEndpointsValidatePatchAndSearchCompleteTags() throws Exception {
        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"organizationName":"","contactEmail":"bad","mission":"Mission","causes":["environment"]}
                                """))
                .andExpect(status().isBadRequest());

        long firstId = createProfile("River Cleanup", "river@example.test", "environment");
        createProfile("Environmental Group", "environment@example.test", "environmental");

        mockMvc.perform(get("/api/profiles/search").param("tag", "ENVIRONMENT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is((int) firstId)));
        mockMvc.perform(get("/api/profiles/search").param("tag", "environmental"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
        mockMvc.perform(get("/api/profiles/{id}", firstId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.organizationName", is("River Cleanup")));

        mockMvc.perform(patch("/api/profiles/{id}", firstId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"mission":"Updated mission","organizationName":null,"contactEmail":null,"causes":null}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.organizationName", is("River Cleanup")))
                .andExpect(jsonPath("$.contactEmail", is("river@example.test")))
                .andExpect(jsonPath("$.mission", is("Updated mission")))
                .andExpect(jsonPath("$.causes[0]", is("environment")));

        mockMvc.perform(patch("/api/profiles/{id}", firstId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"mission":" "}
                                """))
                .andExpect(status().isBadRequest());
        mockMvc.perform(patch("/api/profiles/{id}", firstId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"causes":["environment",null]}
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/profiles/{id}", firstId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"organizationName":"River Cleanup","contactEmail":"river@example.test","mission":"Replaced mission","causes":["community"]}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mission", is("Replaced mission")))
                .andExpect(jsonPath("$.causes[0]", is("community")));

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"organizationName":"Duplicate","contactEmail":"RIVER@example.test","mission":"Mission","causes":["community"]}
                                """))
                .andExpect(status().isConflict());
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"organizationName":"Bad Tags","contactEmail":"bad-tags@example.test","mission":"Mission","causes":[" "]}
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/profiles/search").param("tag", "ENVIRONMENT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
        mockMvc.perform(get("/api/profiles/search").param("tag", "COMMUNITY"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is((int) firstId)));
        mockMvc.perform(get("/api/profiles/search").param("tag", " "))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/profiles/{id}", 999999))
                .andExpect(status().isNotFound());
    }

    @Test
    void shiftEndpointsPersistOwnerAndValidatePatchAndSearchCompleteTags() throws Exception {
        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
        long firstOwnerId = createProfile("First Owner", "first-owner@example.test", "community");
        long secondOwnerId = createProfile("Second Owner", "second-owner@example.test", "community");

        long firstShiftId = createShift("Cleanup", "At the river", "cleanup", firstOwnerId);
        long secondShiftId = createShift("Cleanups", "Different event", "cleanups", firstOwnerId);
        mockMvc.perform(get("/api/listings/search").param("tag", "CLEANUP"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is((int) firstShiftId)));
        mockMvc.perform(get("/api/listings/search").param("tag", "cleanups"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is((int) secondShiftId)));
        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
        mockMvc.perform(get("/api/listings/{id}", firstShiftId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Cleanup")))
                .andExpect(jsonPath("$.ownerId", is((int) firstOwnerId)));
        org.junit.jupiter.api.Assertions.assertEquals(
                firstOwnerId, shifts.findById(firstShiftId).orElseThrow().getOwner().getId());

        mockMvc.perform(patch("/api/listings/{id}", firstShiftId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"Updated location","title":null,"causeTags":null,"ownerId":null}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Cleanup")))
                .andExpect(jsonPath("$.description", is("Updated location")))
                .andExpect(jsonPath("$.causeTags[0]", is("cleanup")))
                .andExpect(jsonPath("$.ownerId", is((int) firstOwnerId)));
        mockMvc.perform(patch("/api/listings/{id}", firstShiftId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":" "}
                                """))
                .andExpect(status().isBadRequest());
        mockMvc.perform(patch("/api/listings/{id}", firstShiftId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"causeTags":[]}
                                """))
                .andExpect(status().isBadRequest());
        mockMvc.perform(patch("/api/listings/{id}", firstShiftId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"causeTags":["cleanup",null]}
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/listings/{id}", firstShiftId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Cleanup","description":"Replacement","causeTags":["community"],"ownerId":%d}
                                """.formatted(secondOwnerId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description", is("Replacement")))
                .andExpect(jsonPath("$.ownerId", is((int) secondOwnerId)));

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Invalid Tags","description":"Description","causeTags":[" "],"ownerId":%d}
                                """.formatted(firstOwnerId)))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Missing Owner","description":"Description","causeTags":["cleanup"],"ownerId":999999}
                                """))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/listings/search").param("tag", "COMMUNITY"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is((int) firstShiftId)));
        mockMvc.perform(get("/api/listings/search").param("tag", "CLEANUPS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is((int) secondShiftId)));
        mockMvc.perform(get("/api/listings/search").param("tag", "missing"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", secondOwnerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is((int) firstShiftId)));
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", 999999))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/listings/{id}", 999999))
                .andExpect(status().isNotFound());
    }

    private long createProfile(String name, String email, String cause) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"organizationName":"%s","contactEmail":"%s","mission":"Mission","causes":["%s"]}
                                """.formatted(name, email, cause)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        return response.get("id").asLong();
    }

    private long createShift(String title, String description, String tag, long ownerId) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"%s","description":"%s","causeTags":["%s"],"ownerId":%d}
                                """.formatted(title, description, tag, ownerId)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        return response.get("id").asLong();
    }
}
