package edu.sst.peertutoringexchange.repository;

import edu.sst.peertutoringexchange.entity.TutorProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TutorProfileRepository extends JpaRepository<TutorProfile, Long> {
    Optional<TutorProfile> findByEmailIgnoreCase(String email);
    Optional<TutorProfile> findByAccount_Id(Long accountId);

    @Query("select distinct p from TutorProfile p join p.tags tag where lower(tag) = lower(:tag)")
    List<TutorProfile> findDistinctByTag(@Param("tag") String tag);
}
