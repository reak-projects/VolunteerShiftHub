package edu.sst.volunteershifthub.service;
import edu.sst.volunteershifthub.dto.*;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.exception.*;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service
@Transactional
public class OrganizerProfileService {
 private final OrganizerProfileRepository repo;
 public OrganizerProfileService(OrganizerProfileRepository repo){this.repo=repo;}
 public OrganizerProfileResponse create(OrganizerProfileCreateRequest r){
  if(repo.findByEmailIgnoreCase(r.contactEmail()).isPresent()) throw new ConflictException("Contact email already exists");
  OrganizerProfile p=new OrganizerProfile(); p.setOrganizationName(r.organizationName()); p.setContactEmail(r.contactEmail().trim().toLowerCase(Locale.ROOT)); p.setMission(r.mission()); p.setCauses(r.causes());
  try{return map(repo.save(p));}catch(DataIntegrityViolationException e){throw new ConflictException("Contact email already exists");}
 }
 @Transactional(readOnly=true) public List<OrganizerProfileResponse> findAll(){return repo.findAll().stream().map(this::map).toList();}
 @Transactional(readOnly=true) public OrganizerProfileResponse findById(Long id){return map(get(id));}
 public OrganizerProfileResponse replace(Long id, OrganizerProfileReplaceRequest r){
  OrganizerProfile p=get(id); repo.findByEmailIgnoreCase(r.contactEmail()).filter(x->!x.getId().equals(id)).ifPresent(x->{throw new ConflictException("Contact email already exists");});
  p.setOrganizationName(r.organizationName());p.setContactEmail(r.contactEmail().trim().toLowerCase(Locale.ROOT));p.setMission(r.mission());p.setCauses(r.causes());
  try{return map(repo.save(p));}catch(DataIntegrityViolationException e){throw new ConflictException("Contact email already exists");}
 }
 public OrganizerProfileResponse patch(Long id, OrganizerProfilePatchRequest r){
  OrganizerProfile p=get(id);
  if(r.organizationName()!=null)p.setOrganizationName(nonblank(r.organizationName(),"organizationName"));
  if(r.contactEmail()!=null){if(!r.contactEmail().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))throw new BadRequestException("Invalid contactEmail"); repo.findByEmailIgnoreCase(r.contactEmail()).filter(x->!x.getId().equals(id)).ifPresent(x->{throw new ConflictException("Contact email already exists");});p.setContactEmail(r.contactEmail().trim().toLowerCase(Locale.ROOT));}
  if(r.mission()!=null)p.setMission(nonblank(r.mission(),"mission"));
  if(r.causes()!=null){if(r.causes().isEmpty())throw new BadRequestException("causes cannot be empty");p.setCauses(r.causes());}
  return map(repo.save(p));
 }
 @Transactional(readOnly=true) public List<OrganizerProfileResponse> searchByTag(String tag){return repo.findDistinctByTag(tag).stream().map(this::map).toList();}
 private OrganizerProfile get(Long id){return repo.findById(id).orElseThrow(()->new NotFoundException("Organizer profile not found: "+id));}
 private String nonblank(String v,String f){if(v.isBlank())throw new BadRequestException(f+" cannot be blank");return v;}
 private OrganizerProfileResponse map(OrganizerProfile p){return new OrganizerProfileResponse(p.getId(),p.getOrganizationName(),p.getContactEmail(),p.getMission(),new LinkedHashSet<>(p.getCauses()));}
}
