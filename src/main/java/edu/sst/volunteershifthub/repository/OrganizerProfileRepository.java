package edu.sst.volunteershifthub.repository;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
public interface OrganizerProfileRepository extends JpaRepository<OrganizerProfile,Long> {
 @Query("select p from OrganizerProfile p where lower(p.contactEmail)=lower(:email)")
 Optional<OrganizerProfile> findByEmailIgnoreCase(@Param("email") String email);
 @Query("select distinct p from OrganizerProfile p join p.causes c where lower(c)=lower(:tag)")
 java.util.List<OrganizerProfile> findDistinctByTag(@Param("tag") String tag);
}
