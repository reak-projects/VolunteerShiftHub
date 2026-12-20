package edu.sst.volunteershifthub.entity;
import jakarta.persistence.*;
import java.util.*;
@Entity
@Table(name="volunteer_shifts")
public class VolunteerShift {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String title;
 @Column(nullable=false, length=3000) private String description;
 @ElementCollection(fetch=FetchType.EAGER) @CollectionTable(name="shift_cause_tags", joinColumns=@JoinColumn(name="shift_id"))
 @Column(name="tag", nullable=false) private Set<String> causeTags = new LinkedHashSet<>();
 @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="owner_id", nullable=false) private OrganizerProfile owner;
 public VolunteerShift() {}
 public Long getId(){return id;} public void setId(Long id){this.id=id;}
 public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public Set<String> getCauseTags(){return causeTags;} public void setCauseTags(Set<String> v){causeTags=v==null?new LinkedHashSet<>():v;}
 public OrganizerProfile getOwner(){return owner;} public void setOwner(OrganizerProfile v){owner=v;}
}
