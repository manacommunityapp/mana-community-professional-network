package com.cpn.domain.profile.model;

import com.cpn.domain.common.TenantAwareEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Profile extends TenantAwareEntity {

    @Column(nullable = false, unique = true)
    private UUID userId;

    private String fullName;
    private String headline;
    private String profession;
    private String company;
    private Integer experienceYears;
    private String industry;
    
    @Column(length = 2000)
    private String summary;
    
    private String location;
    private String communityId;
    private String communityName;
    
    @Column(length = 1000)
    private String lookingFor; // Mentorship, Startups, Job Opportunities
    
    @Column(length = 1000)
    private String canHelpWith; // System Design, AWS, Spring Boot
    
    @Column(length = 1000)
    private String interests; // Cloud, AI, Architecture
    
    @Column(length = 1000)
    private String servicesOffered; // Architectural Review, Consultation
    
    private String availability; // Weekends 5-7 PM, Part-time
    
    @Builder.Default
    private boolean isDiscoverable = true;
    
    @Builder.Default
    private String visibilityScope = "COMMUNITY_ONLY"; // COMMUNITY_ONLY, PUBLIC, PRIVATE
    
    @Builder.Default
    private boolean showProfession = true;
    
    @Builder.Default
    private boolean showSkills = true;
    
    @Builder.Default
    private boolean showCompany = true;
    
    @Builder.Default
    private boolean showEmail = false;
    
    @Builder.Default
    private boolean showPhone = false;
    
    @Builder.Default
    private boolean showResume = false;
    
    @Builder.Default
    private boolean allowRecruiterContact = true;
    
    @Builder.Default
    private boolean allowMentorshipRequests = true;
    
    @Builder.Default
    private String contactPreference = "IN_APP_MESSAGE"; // IN_APP_MESSAGE, EMAIL, PHONE
    
    @Builder.Default
    private boolean isOpenToWork = false;
    
    @Builder.Default
    private boolean isMentor = false;
    
    @Builder.Default
    private boolean isFreelancer = false;
    
    @Builder.Default
    private boolean teachesInAcademy = false;
    
    @Column(length = 1000)
    private String academyCourses; // "Spring Boot Workshop, AWS Fundamentals"
    
    private String githubUrl;
    private String linkedinUrl;
    private String portfolioUrl;
    private String resumeUrl;
    
    @Column(length = 1000)
    private String reputationBadges; // "COMMUNITY_VERIFIED,TOP_MENTOR,ACADEMY_INSTRUCTOR"
    
    private Integer aiCompletionScore;

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ProfileSkill> skills = new ArrayList<>();

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<WorkExperience> experiences = new ArrayList<>();

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Education> educations = new ArrayList<>();
}
