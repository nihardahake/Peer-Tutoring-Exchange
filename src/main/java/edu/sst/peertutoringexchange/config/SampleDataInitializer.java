package edu.sst.peertutoringexchange.config;

import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Component
public class SampleDataInitializer implements ApplicationRunner {
    private final TutorProfileRepository profileRepository;
    private final TutoringOfferRepository offerRepository;

    public SampleDataInitializer(TutorProfileRepository profileRepository,
                                 TutoringOfferRepository offerRepository) {
        this.profileRepository = profileRepository;
        this.offerRepository = offerRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        TutorProfile asha = profileRepository.findByEmailIgnoreCase("asha@example.test")
                .orElseGet(() -> {
                    TutorProfile profile = new TutorProfile();
                    profile.setName("Asha Rao");
                    profile.setEmail("asha@example.test");
                    profile.setBio("Teaches Java to beginners");
                    profile.setTags(Set.of("java"));
                    return profileRepository.save(profile);
                });

        boolean offerExists = offerRepository.findByOwner_Id(asha.getId()).stream()
                .anyMatch(offer -> "Java collections practice".equalsIgnoreCase(offer.getTitle()));
        if (!offerExists) {
            TutoringOffer offer = new TutoringOffer();
            offer.setTitle("Java collections practice");
            offer.setDescription("Beginner exercises on lists and maps");
            offer.setTags(Set.of("collections"));
            offer.setOwner(asha);
            offerRepository.save(offer);
        }
    }
}
