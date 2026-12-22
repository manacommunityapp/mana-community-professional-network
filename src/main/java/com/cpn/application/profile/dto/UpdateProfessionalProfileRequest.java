package com.cpn.application.profile.dto;

import java.util.List;

public record UpdateProfessionalProfileRequest(
        String fullName,
        String headline,
        String profession,
        String company,
        Integer experienceYears,
        String industry,
        String summary,
        String location,
        String communityId,
        String communityName,
        String lookingFor,
        String canHelpWith,
        String interests,
        String servicesOffered,
        String availability,
        boolean isOpenToWork,
        boolean isMentor,
        boolean isFreelancer,
        boolean teachesInAcademy,
        String academyCourses,
        String githubUrl,
        String linkedinUrl,
        String portfolioUrl,
        String resumeUrl,
        List<String> skills
) {}
