package edu.sst.volunteershifthub.controller;
import edu.sst.volunteershifthub.dto.*;
import edu.sst.volunteershifthub.service.OrganizerProfileService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/profiles")
public class OrganizerProfileController {
 private final OrganizerProfileService service;
 public OrganizerProfileController(OrganizerProfileService service){this.service=service;}
 @PostMapping public ResponseEntity<OrganizerProfileResponse> create(@Valid @RequestBody OrganizerProfileCreateRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(r));}
 @GetMapping public List<OrganizerProfileResponse> findAll(){return service.findAll();}
 @GetMapping("/{id}") public OrganizerProfileResponse findById(@PathVariable Long id){return service.findById(id);}
 @PutMapping("/{id}") public OrganizerProfileResponse replace(@PathVariable Long id,@Valid @RequestBody OrganizerProfileReplaceRequest r){return service.replace(id,r);}
 @PatchMapping("/{id}") public OrganizerProfileResponse patch(@PathVariable Long id,@Valid @RequestBody OrganizerProfilePatchRequest r){return service.patch(id,r);}
 @GetMapping("/search") public List<OrganizerProfileResponse> searchByTag(@RequestParam String tag){return service.searchByTag(tag);}
}
