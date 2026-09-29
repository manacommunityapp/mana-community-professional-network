package com.cpn.application.profile.dto;

public record UpdateProfilePrivacyRequest(
        boolean isDiscoverable,
        String visibilityScope,
        boolean showProfession,
        boolean showSkills,
        boolean showCompany,
        boolean showEmail,
        boolean showPhone,
        boolean showResume,
        boolean allowRecruiterContact,
        boolean allowMentorshipRequests,
        String contactPreference
) {}
