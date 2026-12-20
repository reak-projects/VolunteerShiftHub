package edu.sst.volunteershifthub.entity;
import jakarta.persistence.*;
import java.util.*;
@Entity
@Table(name="organizer_profiles", uniqueConstraints=@UniqueConstraint(columnNames="contact_email"))
public class OrganizerProfile {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="organization_name", nullable=false) private String organizationName;
 @Column(name="contact_email", nullable=false, unique=true) private String contactEmail;
 @Column(length=2000) private String mission;
 @ElementCollection(fetch=FetchType.EAGER) @CollectionTable(name="organizer_causes", joinColumns=@JoinColumn(name="organizer_id"))
 @Column(name="cause", nullable=false) private Set<String> causes = new LinkedHashSet<>();
 @OneToMany(mappedBy="owner", cascade=CascadeType.ALL, orphanRemoval=false) private List<VolunteerShift> listings = new ArrayList<>();
 public OrganizerProfile() {}
 public Long getId(){return id;} public void setId(Long id){this.id=id;}
 public String getOrganizationName(){return organizationName;} public void setOrganizationName(String v){organizationName=v;}
 public String getContactEmail(){return contactEmail;} public void setContactEmail(String v){contactEmail=v;}
 public String getMission(){return mission;} public void setMission(String v){mission=v;}
 public Set<String> getCauses(){return causes;} public void setCauses(Set<String> v){causes=v==null?new LinkedHashSet<>():v;}
 public List<VolunteerShift> getListings(){return listings;} public void setListings(List<VolunteerShift> v){listings=v;}
}
