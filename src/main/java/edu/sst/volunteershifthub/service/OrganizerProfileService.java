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
  String email=normalizeEmail(r.contactEmail());
  if(repo.findByEmailIgnoreCase(email).isPresent()) throw new ConflictException("Contact email already exists");
  OrganizerProfile p=new OrganizerProfile(); p.setOrganizationName(r.organizationName()); p.setContactEmail(email); p.setMission(r.mission()); p.setCauses(r.causes());
  try{return map(repo.saveAndFlush(p));}catch(DataIntegrityViolationException e){throw new ConflictException("Contact email already exists");}
 }
 @Transactional(readOnly=true) public List<OrganizerProfileResponse> findAll(){return repo.findAll().stream().map(this::map).toList();}
 @Transactional(readOnly=true) public OrganizerProfileResponse findById(Long id){return map(get(id));}
 public OrganizerProfileResponse replace(Long id, OrganizerProfileReplaceRequest r){
  OrganizerProfile p=get(id); String email=normalizeEmail(r.contactEmail()); repo.findByEmailIgnoreCase(email).filter(x->!x.getId().equals(id)).ifPresent(x->{throw new ConflictException("Contact email already exists");});
  p.setOrganizationName(r.organizationName());p.setContactEmail(email);p.setMission(r.mission());p.setCauses(r.causes());
  try{return map(repo.saveAndFlush(p));}catch(DataIntegrityViolationException e){throw new ConflictException("Contact email already exists");}
 }
 public OrganizerProfileResponse patch(Long id, OrganizerProfilePatchRequest r){
  OrganizerProfile p=get(id);
  if(r.organizationName()!=null)p.setOrganizationName(nonblank(r.organizationName(),"organizationName"));
  if(r.contactEmail()!=null){String email=normalizeEmail(r.contactEmail());repo.findByEmailIgnoreCase(email).filter(x->!x.getId().equals(id)).ifPresent(x->{throw new ConflictException("Contact email already exists");});p.setContactEmail(email);}
  if(r.mission()!=null)p.setMission(nonblank(r.mission(),"mission"));
  if(r.causes()!=null){validateTags(r.causes(),"causes");p.setCauses(r.causes());}
  try{return map(repo.saveAndFlush(p));}catch(DataIntegrityViolationException e){throw new ConflictException("Contact email already exists");}
 }
 @Transactional(readOnly=true) public List<OrganizerProfileResponse> searchByTag(String tag){return repo.findDistinctByTag(requiredTag(tag)).stream().map(this::map).toList();}
 private OrganizerProfile get(Long id){return repo.findById(id).orElseThrow(()->new NotFoundException("Organizer profile not found: "+id));}
 private String nonblank(String v,String f){if(v.isBlank())throw new BadRequestException(f+" cannot be blank");return v;}
 private String normalizeEmail(String email){String normalized=email==null?"":email.trim();if(!normalized.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))throw new BadRequestException("Invalid contactEmail");return normalized.toLowerCase(Locale.ROOT);}
 private String requiredTag(String tag){if(tag==null||tag.isBlank())throw new BadRequestException("tag cannot be blank");return tag;}
 private void validateTags(Set<String> values,String field){if(values.isEmpty()||values.stream().anyMatch(value->value==null||value.isBlank()))throw new BadRequestException(field+" must contain non-blank values");}
 private OrganizerProfileResponse map(OrganizerProfile p){return new OrganizerProfileResponse(p.getId(),p.getOrganizationName(),p.getContactEmail(),p.getMission(),new LinkedHashSet<>(p.getCauses()));}
}
