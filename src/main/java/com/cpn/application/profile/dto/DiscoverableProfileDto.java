package com.cpn.application.profile.dto;

import java.util.List;
import java.util.UUID;

public record DiscoverableProfileDto(
        UUID id,
        UUID userId,
        String fullName,
        String headline,
        String profession,
        String company,
        Integer experienceYears,
        String industry,
        String location,
        String communityId,
        String communityName,
        String lookingFor,
        String canHelpWith,
        String interests,
        String servicesOffered,
        String availability,
        boolean isMentor,
        boolean isFreelancer,
        boolean teachesInAcademy,
        String academyCourses,
        String reputationBadges,
        Integer aiCompletionScore,
        String contactPreference,
        boolean allowRecruiterContact,
        boolean allowMentorshipRequests,
        String email,
        String phone,
        String resumeUrl,
        String linkedinUrl,
        String githubUrl,
        List<String> skills
) {}
