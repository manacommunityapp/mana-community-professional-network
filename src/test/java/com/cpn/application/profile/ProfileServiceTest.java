package com.cpn.application.profile;

import com.cpn.application.profile.dto.DiscoverableProfileDto;
import com.cpn.application.profile.dto.UpdateProfessionalProfileRequest;
import com.cpn.application.profile.dto.UpdateProfilePrivacyRequest;
import com.cpn.domain.profile.model.Profile;
import com.cpn.domain.profile.model.ProfileSkill;
import com.cpn.domain.profile.repository.ProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfileServiceTest {

    @Mock
    private ProfileRepository profileRepository;

    @InjectMocks
    private ProfileService profileService;

    private UUID userId;
    private Profile testProfile;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        testProfile = Profile.builder()
                .userId(userId)
                .fullName("John Developer")
                .headline("Staff Software Engineer")
                .profession("Software Engineer")
                .company("Mana Tech")
                .experienceYears(10)
                .industry("Fintech")
                .skills(new ArrayList<>())
                .isDiscoverable(true)
                .showProfession(true)
                .showCompany(false) // confidential company
                .showSkills(true)
                .build();
        testProfile.setId(UUID.randomUUID());
    }

    @Test
    @DisplayName("getProfileByUserId: returns existing profile when found")
    void testGetProfileByUserId_found() {
        when(profileRepository.findByUserId(userId)).thenReturn(Optional.of(testProfile));

        Profile result = profileService.getProfileByUserId(userId);

        assertThat(result).isNotNull();
        assertThat(result.getFullName()).isEqualTo("John Developer");
        verify(profileRepository).findByUserId(userId);
    }

    @Test
    @DisplayName("getProfileByUserId: creates and saves default profile when not found")
    void testGetProfileByUserId_notFoundCreatesDefault() {
        when(profileRepository.findByUserId(userId)).thenReturn(Optional.empty());
        when(profileRepository.save(any(Profile.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Profile result = profileService.getProfileByUserId(userId);

        assertThat(result).isNotNull();
        assertThat(result.getUserId()).isEqualTo(userId);
        assertThat(result.isDiscoverable()).isTrue();
        verify(profileRepository).save(any(Profile.class));
    }

    @Test
    @DisplayName("updateProfessionalProfile: updates fields, skills and calculates score")
    void testUpdateProfessionalProfile() {
        when(profileRepository.findByUserId(userId)).thenReturn(Optional.of(testProfile));
        when(profileRepository.save(any(Profile.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UpdateProfessionalProfileRequest req = new UpdateProfessionalProfileRequest(
                "John Senior Architect",
                "Principal Distributed Systems Architect",
                "Architect",
                "Mana Global",
                12,
                "Cloud & Fintech",
                "Experienced architect",
                "Bangalore",
                "COMM-101",
                "Mana Residency",
                "Architecture advisory",
                "System design",
                "Distributed systems",
                "Consulting",
                "Weekends",
                false,
                true,
                false,
                false,
                null,
                "https://github.com/johndev",
                "https://linkedin.com/in/johndev",
                null,
                null,
                List.of("Java", "Spring Boot", "Kafka")
        );

        Profile updated = profileService.updateProfessionalProfile(userId, req);

        assertThat(updated.getFullName()).isEqualTo("John Senior Architect");
        assertThat(updated.getHeadline()).isEqualTo("Principal Distributed Systems Architect");
        assertThat(updated.isMentor()).isTrue();
        assertThat(updated.getSkills()).hasSize(3);
        assertThat(updated.getAiCompletionScore()).isGreaterThan(0);
        verify(profileRepository).save(testProfile);
    }

    @Test
    @DisplayName("searchDiscoverableProfiles: masks confidential fields for public search")
    void testSearchDiscoverableProfiles_masksConfidentialFields() {
        when(profileRepository.findByIsDiscoverableTrue()).thenReturn(List.of(testProfile));

        List<DiscoverableProfileDto> results = profileService.searchDiscoverableProfiles(null, null, null, null, null);

        assertThat(results).hasSize(1);
        DiscoverableProfileDto dto = results.get(0);
        assertThat(dto.fullName()).isEqualTo("John Developer");
        assertThat(dto.profession()).isEqualTo("Software Engineer");
        // showCompany is false, so it should be masked
        assertThat(dto.company()).isEqualTo("Confidential Company");
    }

    @Test
    @DisplayName("getMyDiscoverableProfile: unmasks confidential fields for owner")
    void testGetMyDiscoverableProfile_unmasksForOwner() {
        when(profileRepository.findByUserId(userId)).thenReturn(Optional.of(testProfile));

        DiscoverableProfileDto dto = profileService.getMyDiscoverableProfile(userId);

        assertThat(dto).isNotNull();
        // For owner, company is unmasked
        assertThat(dto.company()).isEqualTo("Mana Tech");
    }
}
