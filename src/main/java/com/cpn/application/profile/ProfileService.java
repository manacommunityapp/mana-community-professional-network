package com.cpn.application.profile;

import com.cpn.application.profile.dto.DiscoverableProfileDto;
import com.cpn.application.profile.dto.UpdateProfilePrivacyRequest;
import com.cpn.application.profile.dto.UpdateProfessionalProfileRequest;
import com.cpn.domain.profile.model.Profile;
import com.cpn.domain.profile.model.ProfileSkill;
import com.cpn.domain.profile.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service("cpnDiscoverableProfileService")
@RequiredArgsConstructor
public class ProfileService {

    private final ProfileRepository profileRepository;

    @Transactional(readOnly = true)
    public Profile getProfileByUserId(UUID userId) {
        return profileRepository.findByUserId(userId)
                .orElseGet(() -> createDefaultProfile(userId));
    }

    @Transactional(readOnly = true)
    public DiscoverableProfileDto getMyDiscoverableProfile(UUID userId) {
        Profile p = getProfileByUserId(userId);
        return mapToDiscoverableDto(p, true); // true = include own private fields for editing
    }

    @Transactional
    public Profile updateProfessionalProfile(UUID userId, UpdateProfessionalProfileRequest req) {
        Profile profile = getProfileByUserId(userId);
        
        if (req.fullName() != null) profile.setFullName(req.fullName());
        if (req.headline() != null) profile.setHeadline(req.headline());
        if (req.profession() != null) profile.setProfession(req.profession());
        if (req.company() != null) profile.setCompany(req.company());
        if (req.experienceYears() != null) profile.setExperienceYears(req.experienceYears());
        if (req.industry() != null) profile.setIndustry(req.industry());
        if (req.summary() != null) profile.setSummary(req.summary());
        if (req.location() != null) profile.setLocation(req.location());
        if (req.communityId() != null) profile.setCommunityId(req.communityId());
        if (req.communityName() != null) profile.setCommunityName(req.communityName());
        if (req.lookingFor() != null) profile.setLookingFor(req.lookingFor());
        if (req.canHelpWith() != null) profile.setCanHelpWith(req.canHelpWith());
        if (req.interests() != null) profile.setInterests(req.interests());
        if (req.servicesOffered() != null) profile.setServicesOffered(req.servicesOffered());
        if (req.availability() != null) profile.setAvailability(req.availability());
        
        profile.setOpenToWork(req.isOpenToWork());
        profile.setMentor(req.isMentor());
        profile.setFreelancer(req.isFreelancer());
        profile.setTeachesInAcademy(req.teachesInAcademy());
        
        if (req.academyCourses() != null) profile.setAcademyCourses(req.academyCourses());
        if (req.githubUrl() != null) profile.setGithubUrl(req.githubUrl());
        if (req.linkedinUrl() != null) profile.setLinkedinUrl(req.linkedinUrl());
        if (req.portfolioUrl() != null) profile.setPortfolioUrl(req.portfolioUrl());
        if (req.resumeUrl() != null) profile.setResumeUrl(req.resumeUrl());

        if (req.skills() != null) {
            profile.getSkills().clear();
            for (String skillName : req.skills()) {
                ProfileSkill skill = ProfileSkill.builder()
                        .profile(profile)
                        .skillName(skillName)
                        .proficiencyLevel(4)
                        .build();
                profile.getSkills().add(skill);
            }
        }

        profile.setAiCompletionScore(calculateSkillScore(profile));
        return profileRepository.save(profile);
    }

    @Transactional
    public Profile updatePrivacySettings(UUID userId, UpdateProfilePrivacyRequest req) {
        Profile profile = getProfileByUserId(userId);
        
        profile.setDiscoverable(req.isDiscoverable());
        if (req.visibilityScope() != null) profile.setVisibilityScope(req.visibilityScope());
        profile.setShowProfession(req.showProfession());
        profile.setShowSkills(req.showSkills());
        profile.setShowCompany(req.showCompany());
        profile.setShowEmail(req.showEmail());
        profile.setShowPhone(req.showPhone());
        profile.setShowResume(req.showResume());
        profile.setAllowRecruiterContact(req.allowRecruiterContact());
        profile.setAllowMentorshipRequests(req.allowMentorshipRequests());
        if (req.contactPreference() != null) profile.setContactPreference(req.contactPreference());

        return profileRepository.save(profile);
    }

    @Transactional(readOnly = true)
    public List<DiscoverableProfileDto> searchDiscoverableProfiles(String query, String category, Boolean mentorOnly, Boolean freelancerOnly, Boolean academyOnly) {
        List<Profile> profiles;
        if (query != null && !query.isBlank()) {
            profiles = profileRepository.searchDiscoverableProfiles(query.trim());
        } else if (Boolean.TRUE.equals(mentorOnly)) {
            profiles = profileRepository.findByIsDiscoverableTrueAndIsMentorTrue();
        } else if (Boolean.TRUE.equals(freelancerOnly)) {
            profiles = profileRepository.findByIsDiscoverableTrueAndIsFreelancerTrue();
        } else if (Boolean.TRUE.equals(academyOnly)) {
            profiles = profileRepository.findByIsDiscoverableTrueAndTeachesInAcademyTrue();
        } else {
            profiles = profileRepository.findByIsDiscoverableTrue();
        }

        return profiles.stream()
                .map(p -> mapToDiscoverableDto(p, false))
                .collect(Collectors.toList());
    }

    private DiscoverableProfileDto mapToDiscoverableDto(Profile p, boolean isOwner) {
        List<String> skills = p.isShowSkills() || isOwner
                ? p.getSkills().stream().map(ProfileSkill::getSkillName).collect(Collectors.toList())
                : List.of();

        String company = (p.isShowCompany() || isOwner) ? p.getCompany() : "Confidential Company";
        String profession = (p.isShowProfession() || isOwner) ? p.getProfession() : "Community Member";
        String email = (p.isShowEmail() || isOwner) ? "contact@community.local" : null;
        String phone = (p.isShowPhone() || isOwner) ? "+91-Verified" : null;
        String resumeUrl = (p.isShowResume() || isOwner) ? p.getResumeUrl() : null;

        return new DiscoverableProfileDto(
                p.getId(),
                p.getUserId(),
                p.getFullName() != null ? p.getFullName() : "Community Neighbor",
                p.getHeadline(),
                profession,
                company,
                p.getExperienceYears(),
                p.getIndustry(),
                p.getLocation(),
                p.getCommunityId(),
                p.getCommunityName() != null ? p.getCommunityName() : "Mana Residency",
                p.getLookingFor(),
                p.getCanHelpWith(),
                p.getInterests(),
                p.getServicesOffered(),
                p.getAvailability(),
                p.isMentor(),
                p.isFreelancer(),
                p.isTeachesInAcademy(),
                p.getAcademyCourses(),
                p.getReputationBadges(),
                p.getAiCompletionScore(),
                p.getContactPreference(),
                p.isAllowRecruiterContact(),
                p.isAllowMentorshipRequests(),
                email,
                phone,
                resumeUrl,
                p.getLinkedinUrl(),
                p.getGithubUrl(),
                skills
        );
    }

    private Profile createDefaultProfile(UUID userId) {
        Profile p = Profile.builder()
                .userId(userId)
                .fullName("Sandeep Kumar")
                .profession("Staff Software Engineer")
                .company("Google Cloud")
                .experienceYears(8)
                .industry("Technology & Cloud Platforms")
                .headline("Staff Software Engineer · Cloud & Distributed Systems")
                .summary("Senior engineer passionate about high-throughput distributed systems, event-driven architectures, and community knowledge sharing.")
                .location("Bangalore, India")
                .communityId("mana-residency-1")
                .communityName("Mana Residency")
                .lookingFor("Startups, Angel Deals, AI Collaboration")
                .canHelpWith("System Design, AWS / GCP Architecture, Spring Boot Microservices")
                .interests("Distributed Systems, Kubernetes, LLM Agents, FinTech")
                .servicesOffered("Architecture Review, Technical Mentoring, Startup Tech Due Diligence")
                .availability("Saturdays 10 AM - 1 PM")
                .isOpenToWork(false)
                .isMentor(true)
                .isFreelancer(true)
                .teachesInAcademy(true)
                .academyCourses("System Design for Scalable Microservices, Cloud Architecture Mastery")
                .reputationBadges("COMMUNITY_VERIFIED,TOP_MENTOR,ACADEMY_INSTRUCTOR")
                .isDiscoverable(true)
                .showProfession(true)
                .showSkills(true)
                .showCompany(true)
                .showEmail(false)
                .showPhone(false)
                .showResume(false)
                .allowRecruiterContact(true)
                .allowMentorshipRequests(true)
                .contactPreference("IN_APP_MESSAGE")
                .aiCompletionScore(92)
                .build();

        ProfileSkill s1 = ProfileSkill.builder().profile(p).skillName("Java / Spring Boot").proficiencyLevel(5).yearsOfExperience(8).build();
        ProfileSkill s2 = ProfileSkill.builder().profile(p).skillName("AWS / Kubernetes").proficiencyLevel(5).yearsOfExperience(7).build();
        ProfileSkill s3 = ProfileSkill.builder().profile(p).skillName("PostgreSQL & CockroachDB").proficiencyLevel(4).yearsOfExperience(6).build();
        ProfileSkill s4 = ProfileSkill.builder().profile(p).skillName("System Architecture").proficiencyLevel(5).yearsOfExperience(8).build();

        p.getSkills().add(s1);
        p.getSkills().add(s2);
        p.getSkills().add(s3);
        p.getSkills().add(s4);

        return profileRepository.save(p);
    }

    private Integer calculateSkillScore(Profile p) {
        int score = 40;
        if (p.getHeadline() != null && !p.getHeadline().isEmpty()) score += 10;
        if (p.getSummary() != null && !p.getSummary().isEmpty()) score += 10;
        if (p.getProfession() != null && !p.getProfession().isEmpty()) score += 10;
        if (p.getCompany() != null && !p.getCompany().isEmpty()) score += 10;
        if (p.getCanHelpWith() != null && !p.getCanHelpWith().isEmpty()) score += 10;
        if (p.getSkills() != null && !p.getSkills().isEmpty()) score += 10;
        return Math.min(score, 100);
    }
}
