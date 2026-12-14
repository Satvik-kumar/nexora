package com.nexora.common;

import com.nexora.event.Event;
import com.nexora.event.EventRepository;
import com.nexora.lobby.Channel;
import com.nexora.lobby.ChannelRepository;
import com.nexora.lobby.Lobby;
import com.nexora.lobby.LobbyRepository;
import com.nexora.lobby.Membership;
import com.nexora.lobby.MembershipRepository;
import com.nexora.opportunity.Opportunity;
import com.nexora.opportunity.OpportunityRepository;
import com.nexora.post.Post;
import com.nexora.post.PostRepository;
import com.nexora.user.User;
import com.nexora.user.UserProfile;
import com.nexora.user.UserProfileRepository;
import com.nexora.user.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
@Order(1)
@ConditionalOnProperty(name = "nexora.seed-demo-data", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepo;
    private final UserProfileRepository profileRepo;
    private final LobbyRepository lobbyRepo;
    private final MembershipRepository membershipRepo;
    private final ChannelRepository channelRepo;
    private final PostRepository postRepo;
    private final OpportunityRepository oppRepo;
    private final EventRepository eventRepo;
    private final PasswordEncoder encoder;

    @Value("${nexora.seed-demo-admin:true}")
    private boolean seedDemoAdmin;

    @Value("${nexora.demo-password:Nexora@123}")
    private String demoPassword;

    public DataSeeder(
        UserRepository userRepo,
        UserProfileRepository profileRepo,
        LobbyRepository lobbyRepo,
        MembershipRepository membershipRepo,
        ChannelRepository channelRepo,
        PostRepository postRepo,
        OpportunityRepository oppRepo,
        EventRepository eventRepo,
        PasswordEncoder encoder
    ) {
        this.userRepo = userRepo;
        this.profileRepo = profileRepo;
        this.lobbyRepo = lobbyRepo;
        this.membershipRepo = membershipRepo;
        this.channelRepo = channelRepo;
        this.postRepo = postRepo;
        this.oppRepo = oppRepo;
        this.eventRepo = eventRepo;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (userRepo.count() > 0) return;
        if (demoPassword.isBlank()) {
            throw new IllegalStateException("Set DEMO_PASSWORD when demo data seeding is enabled");
        }

        User student = createUser("Aarav Sharma (Demo)", "student@nexora.dev", "9000000001", "STUDENT", "VERIFIED",
            "B.Tech CSE '26 | Java & Spring Boot", "IIIT Jaipur", "Jaipur", "Malviya Nagar", "Java, Spring Boot, DSA",
            demoPassword);
        User mentor = createUser("Priya Nair (Demo)", "mentor@nexora.dev", "9000000002", "MENTOR", "VERIFIED",
            "Senior Backend Engineer | Distributed Systems", "FinTech Corp", "Noida", "Sector 62", "Java, PostgreSQL, System Design",
            seedDemoAdmin ? demoPassword : UUID.randomUUID().toString());
        if (seedDemoAdmin) {
            createUser("Nexora Admin (Demo)", "admin@nexora.dev", "9000000003", "ADMIN", "VERIFIED",
                "Platform Trust & Safety", "Nexora", "Gurgaon", "Cyber Hub", "Moderation, Security", demoPassword);
        }

        Lobby campus = createLobby("IIIT Jaipur Campus", "iiit-jaipur", "Verified campus community for students, projects, and placements.", "CAMPUS", "Jaipur", true, 420);
        Lobby javaLobby = createLobby("Java & Spring Boot Builders", "java-spring-boot", "Deep-dive backend engineering, doubts, and architecture reviews.", "INTEREST", null, true, 1280);
        Lobby noidaLobby = createLobby("Noida Sector 62 Corridor", "noida-sector-62", "No-broker flatmates, commute carpools, and local tech meetups.", "LOCALITY", "Noida", true, 640);
        Lobby careerLobby = createLobby("Backend Careers & Referrals", "backend-careers", "Verified employee referrals, mock interviews, and resume reviews.", "COMPANY", "Gurgaon", true, 890);

        joinLobby(student, campus);
        joinLobby(student, javaLobby);
        joinLobby(mentor, javaLobby);
        joinLobby(mentor, noidaLobby);
        joinLobby(mentor, careerLobby);

        for (Lobby l : List.of(campus, javaLobby, noidaLobby, careerLobby)) {
            createChannel(l.getId(), "Doubts & Learning", "doubts", "Ask technical questions and get verified answers");
            createChannel(l.getId(), "Jobs & Internships", "jobs", "Verified openings and internships");
            createChannel(l.getId(), "Announcements", "announcements", "Official lobby updates");
        }

        Post p1 = new Post();
        p1.setId(UUID.randomUUID());
        p1.setAuthorId(student.getId());
        p1.setLobbyId(javaLobby.getId());
        p1.setPostType("DOUBT");
        p1.setTitle("How should I structure JWT refresh token rotation in Spring Security 6?");
        p1.setContent("I am building a stateless REST API with Spring Boot 3. Should refresh tokens be stored hashed in PostgreSQL or Redis?");
        p1.setTags("spring-boot,jwt,security");
        p1.setHelpfulCount(14);
        postRepo.save(p1);

        Post p2 = new Post();
        p2.setId(UUID.randomUUID());
        p2.setAuthorId(mentor.getId());
        p2.setLobbyId(noidaLobby.getId());
        p2.setPostType("LISTING");
        p2.setTitle("1BHK/Shared Flat near Noida Sector 62 Metro (No Broker)");
        p2.setContent("Verified working professional looking for 1 flatmate. Walking distance to Sector 62 metro. Rent ₹11,500/month.");
        p2.setTags("flatmate,noida,no-broker");
        p2.setHelpfulCount(9);
        postRepo.save(p2);

        Opportunity opp = new Opportunity();
        opp.setId(UUID.randomUUID());
        opp.setPosterId(mentor.getId());
        opp.setTitle("Backend Engineer Intern (Java / Spring Boot)");
        opp.setCompany("FinTech Corp");
        opp.setOpportunityType("INTERNSHIP");
        opp.setWorkMode("HYBRID");
        opp.setLocation("Noida, Sector 62");
        opp.setExperienceRange("0-1 years");
        opp.setSkills("Java 17, Spring Boot, PostgreSQL");
        opp.setDescription("6-month internship working on high-throughput payment APIs with mentorship.");
        opp.setVerifiedPoster(true);
        oppRepo.save(opp);

        Event ev = new Event();
        ev.setId(UUID.randomUUID());
        ev.setHostId(mentor.getId());
        ev.setLobbyId(javaLobby.getId());
        ev.setTitle("Live System Design & Spring Boot Mock Interview");
        ev.setDescription("Interactive 60-minute session covering modular monoliths, caching, and SQL indexing.");
        ev.setEventType("MOCK_INTERVIEW");
        ev.setVirtual(true);
        ev.setLocationOrLink("https://meet.nexora.dev/demo-session");
        ev.setEventDate(Instant.now().plusSeconds(86400 * 4));
        ev.setCapacity(100);
        ev.setAttendeeCount(38);
        eventRepo.save(ev);
    }

    private User createUser(String name, String email, String mobile, String role, String verStatus,
                            String headline, String org, String city, String locality, String skills, String password) {
        User u = new User();
        u.setId(UUID.randomUUID());
        u.setFullName(name);
        u.setEmail(email);
        u.setMobile(mobile);
        u.setPasswordHash(encoder.encode(password));
        u.setRole(role);
        u.setOtpVerified(true);
        u.setVerificationStatus(verStatus);
        userRepo.save(u);

        UserProfile p = new UserProfile();
        p.setId(UUID.randomUUID());
        p.setUserId(u.getId());
        p.setHeadline(headline);
        p.setInstitutionOrCompany(org);
        p.setCity(city);
        p.setLocality(locality);
        p.setSkills(skills);
        p.setReputationScore(120);
        profileRepo.save(p);
        return u;
    }

    private Lobby createLobby(String name, String slug, String desc, String type, String city, boolean verified, int count) {
        Lobby l = new Lobby();
        l.setId(UUID.randomUUID());
        l.setName(name);
        l.setSlug(slug);
        l.setDescription(desc);
        l.setLobbyType(type);
        l.setCity(city);
        l.setVerified(verified);
        l.setMemberCount(count);
        return lobbyRepo.save(l);
    }

    private void createChannel(UUID lobbyId, String name, String slug, String desc) {
        Channel c = new Channel();
        c.setId(UUID.randomUUID());
        c.setLobbyId(lobbyId);
        c.setName(name);
        c.setSlug(slug);
        c.setDescription(desc);
        channelRepo.save(c);
    }

    private void joinLobby(User user, Lobby lobby) {
        Membership membership = new Membership();
        membership.setId(UUID.randomUUID());
        membership.setUserId(user.getId());
        membership.setLobbyId(lobby.getId());
        membershipRepo.save(membership);
    }
}
