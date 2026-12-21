package edu.sst.volunteershifthub.service;
import edu.sst.volunteershifthub.dto.*;
import edu.sst.volunteershifthub.entity.*;
import edu.sst.volunteershifthub.exception.*;
import edu.sst.volunteershifthub.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service
@Transactional
public class VolunteerShiftService {
 private final VolunteerShiftRepository repo; private final OrganizerProfileRepository owners;
 public VolunteerShiftService(VolunteerShiftRepository repo,OrganizerProfileRepository owners){this.repo=repo;this.owners=owners;}
 public VolunteerShiftResponse create(VolunteerShiftCreateRequest r){VolunteerShift s=new VolunteerShift();s.setTitle(r.title());s.setDescription(r.description());s.setCauseTags(r.causeTags());s.setOwner(owner(r.ownerId()));return map(repo.save(s));}
 @Transactional(readOnly=true) public List<VolunteerShiftResponse> findAll(){return repo.findAll().stream().map(this::map).toList();}
 @Transactional(readOnly=true) public VolunteerShiftResponse findById(Long id){return map(get(id));}
 public VolunteerShiftResponse replace(Long id,VolunteerShiftReplaceRequest r){VolunteerShift s=get(id);s.setTitle(r.title());s.setDescription(r.description());s.setCauseTags(r.causeTags());s.setOwner(owner(r.ownerId()));return map(repo.save(s));}
 public VolunteerShiftResponse patch(Long id,VolunteerShiftPatchRequest r){VolunteerShift s=get(id);
  if(r.title()!=null)s.setTitle(nonblank(r.title(),"title")); if(r.description()!=null)s.setDescription(nonblank(r.description(),"description"));
  if(r.causeTags()!=null){validateTags(r.causeTags(),"causeTags");s.setCauseTags(r.causeTags());}
  if(r.ownerId()!=null)s.setOwner(owner(r.ownerId())); return map(repo.save(s));}
 @Transactional(readOnly=true) public List<VolunteerShiftResponse> searchByTag(String tag){return repo.findDistinctByTag(requiredTag(tag)).stream().map(this::map).toList();}
 @Transactional(readOnly=true) public List<VolunteerShiftResponse> findByOwnerId(Long ownerId){if(!owners.existsById(ownerId))throw new NotFoundException("Organizer profile not found: "+ownerId);return repo.findByOwner_Id(ownerId).stream().map(this::map).toList();}
 private VolunteerShift get(Long id){return repo.findById(id).orElseThrow(()->new NotFoundException("Volunteer shift not found: "+id));}
 private OrganizerProfile owner(Long id){return owners.findById(id).orElseThrow(()->new NotFoundException("Organizer profile not found: "+id));}
 private String nonblank(String v,String f){if(v.isBlank())throw new BadRequestException(f+" cannot be blank");return v;}
 private String requiredTag(String tag){if(tag==null||tag.isBlank())throw new BadRequestException("tag cannot be blank");return tag;}
 private void validateTags(Set<String> values,String field){if(values.isEmpty()||values.stream().anyMatch(value->value==null||value.isBlank()))throw new BadRequestException(field+" must contain non-blank values");}
 private VolunteerShiftResponse map(VolunteerShift s){return new VolunteerShiftResponse(s.getId(),s.getTitle(),s.getDescription(),new LinkedHashSet<>(s.getCauseTags()),s.getOwner().getId());}
}
