package kz.careerboost.config;

import kz.careerboost.model.AppUser;
import kz.careerboost.model.Resume;
import kz.careerboost.model.Role;
import kz.careerboost.repository.ResumeRepository;
import kz.careerboost.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Fills an empty database with sample accounts and resumes.
 * Active only with the "demo" or "h2" profile, never in production.
 * All demo accounts use the password "password123".
 */
@Component
@Profile({"demo", "h2"})
public class DemoDataSeeder implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);
    public static final String PASSWORD = "password123";

    private final UserRepository users;
    private final ResumeRepository resumes;
    private final PasswordEncoder encoder;

    public DemoDataSeeder(UserRepository users, ResumeRepository resumes, PasswordEncoder encoder) {
        this.users = users; this.resumes = resumes; this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (users.count() > 0) return;
        String hash = encoder.encode(PASSWORD);
        users.save(new AppUser("hr@kaspi-demo.kz", hash, Role.EMPLOYER));

        candidate(hash, "dana@demo.kz", "Backend Java Developer", "Дана Серікова",
            "Spring Boot және PostgreSQL бойынша 2 жыл тәжірибе. REST API, JWT, Docker.",
            "Java, Spring Boot, PostgreSQL, Docker, JUnit");
        candidate(hash, "arman@demo.kz", "Frontend React Developer", "Арман Қасымов",
            "Жылдам әрі әдемі интерфейстер жасаймын. TypeScript, React, Figma.",
            "JavaScript, TypeScript, React, CSS, Figma");
        candidate(hash, "aigerim@demo.kz", "Data Analyst", "Әйгерім Нұрланқызы",
            "SQL мен Python арқылы деректерді талдаймын, Power BI дашбордтар жасаймын.",
            "SQL, Python, Pandas, Power BI, Excel");
        candidate(hash, "timur@demo.kz", "Fullstack Developer", "Тимур Ахметов",
            "Java backend + React frontend. Студенттік стартапта 3 жоба.",
            "Java, Spring Boot, React, PostgreSQL, Git");
        candidate(hash, "madina@demo.kz", "QA Engineer", "Мадина Әлиева",
            "Қолмен және автоматты тестілеу, Selenium, Postman, CI/CD.",
            "Selenium, Java, Postman, JUnit, Jira");

        log.info("Demo data ready: employer hr@kaspi-demo.kz, candidates *@demo.kz, password '{}'", PASSWORD);
    }

    private void candidate(String hash, String email, String title, String name, String summary, String skills) {
        AppUser u = users.save(new AppUser(email, hash, Role.CANDIDATE));
        resumes.save(new Resume(title, name, email, summary, skills, u));
    }
}
