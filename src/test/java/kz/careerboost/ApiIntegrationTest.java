package kz.careerboost;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** End-to-end API checks against an in-memory H2 database. */
@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    private static final String RESUME = """
        {"title":"Java Developer","fullName":"Aruzhan Example","email":"a@example.com",
         "summary":"Junior Java developer","skills":"Java, Spring Boot, PostgreSQL"}""";

    private String uniqueEmail() { return "u" + UUID.randomUUID().toString().substring(0, 8) + "@test.com"; }

    private String register(String email, String role) throws Exception {
        String body = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"password123\",\"role\":\"" + role + "\"}"))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        return json.readTree(body).get("token").asText();
    }

    private long createResume(String token) throws Exception {
        String body = mvc.perform(post("/api/resumes").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(RESUME))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        JsonNode node = json.readTree(body);
        return node.get("id").asLong();
    }

    @Test
    void registerLoginAndCrudFlow() throws Exception {
        String email = uniqueEmail();
        register(email, "CANDIDATE");

        String login = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email.toUpperCase() + "\",\"password\":\"password123\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.role").value("CANDIDATE"))
            .andReturn().getResponse().getContentAsString();
        String token = json.readTree(login).get("token").asText();

        long id = createResume(token);

        mvc.perform(get("/api/resumes").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].ownerEmail").value(email));

        mvc.perform(put("/api/resumes/" + id).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(RESUME.replace("Java Developer", "Senior Java Developer")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("Senior Java Developer"));

        mvc.perform(get("/api/resumes/" + id + "/preview?template=modern").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.template").value("MODERN"))
            .andExpect(jsonPath("$.content", containsString("<span class=\"tag\">Spring Boot</span>")));

        mvc.perform(delete("/api/resumes/" + id).header("Authorization", "Bearer " + token))
            .andExpect(status().isNoContent());
        mvc.perform(get("/api/resumes/" + id).header("Authorization", "Bearer " + token))
            .andExpect(status().isNotFound());
    }

    @Test
    void requestsWithoutTokenGet401() throws Exception {
        mvc.perform(get("/api/resumes")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/resumes").header("Authorization", "Bearer garbage")).andExpect(status().isUnauthorized());
    }

    @Test
    void duplicateEmailGives409() throws Exception {
        String email = uniqueEmail();
        register(email, "CANDIDATE");
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"password123\"}"))
            .andExpect(status().isConflict());
    }

    @Test
    void wrongPasswordGives401() throws Exception {
        String email = uniqueEmail();
        register(email, "CANDIDATE");
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"wrong-password\"}"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void invalidRegistrationGives400WithFieldErrors() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"not-an-email\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.fields.email").exists())
            .andExpect(jsonPath("$.fields.password").exists());

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"x@test.com\",\"password\":\"password123\",\"role\":\"ADMIN\"}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void candidateCannotTouchSomeoneElsesResume() throws Exception {
        long id = createResume(register(uniqueEmail(), "CANDIDATE"));
        String other = register(uniqueEmail(), "CANDIDATE");
        mvc.perform(delete("/api/resumes/" + id).header("Authorization", "Bearer " + other))
            .andExpect(status().isNotFound());
        mvc.perform(put("/api/resumes/" + id).header("Authorization", "Bearer " + other)
                .contentType(MediaType.APPLICATION_JSON).content(RESUME))
            .andExpect(status().isNotFound());
    }

    @Test
    void employerSeesAllResumesButCannotCreate() throws Exception {
        long id = createResume(register(uniqueEmail(), "CANDIDATE"));
        String employer = register(uniqueEmail(), "EMPLOYER");

        mvc.perform(get("/api/resumes?skill=spring").header("Authorization", "Bearer " + employer))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].id", hasItem((int) id)));
        // "Java" must not match a resume that only has "JavaScript"
        String front = register(uniqueEmail(), "CANDIDATE");
        String fb = mvc.perform(post("/api/resumes").header("Authorization", "Bearer " + front)
                .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"Frontend\",\"fullName\":\"F\",\"skills\":\"JavaScript, React\"}"))
            .andReturn().getResponse().getContentAsString();
        int frontId = json.readTree(fb).get("id").asInt();
        mvc.perform(get("/api/resumes?skill=java").header("Authorization", "Bearer " + employer))
            .andExpect(jsonPath("$[*].id", hasItem((int) id)))
            .andExpect(jsonPath("$[*].id", not(hasItem(frontId))));
        mvc.perform(get("/api/resumes/" + id + "/preview").header("Authorization", "Bearer " + employer))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.template").value("CLASSIC"));
        mvc.perform(post("/api/resumes").header("Authorization", "Bearer " + employer)
                .contentType(MediaType.APPLICATION_JSON).content(RESUME))
            .andExpect(status().isForbidden());
    }

    @Test
    void unknownTemplateGives400AndTemplatesArePublic() throws Exception {
        String token = register(uniqueEmail(), "CANDIDATE");
        long id = createResume(token);
        mvc.perform(get("/api/resumes/" + id + "/preview?template=GOLD").header("Authorization", "Bearer " + token))
            .andExpect(status().isBadRequest());
        mvc.perform(get("/api/templates"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", contains("CLASSIC", "MODERN")));
    }

    @Test
    void previewEscapesHtml() throws Exception {
        String token = register(uniqueEmail(), "CANDIDATE");
        String body = mvc.perform(post("/api/resumes").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"<script>alert(1)</script>\",\"fullName\":\"X\"}"))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long id = json.readTree(body).get("id").asLong();
        mvc.perform(get("/api/resumes/" + id + "/preview?template=MODERN").header("Authorization", "Bearer " + token))
            .andExpect(jsonPath("$.content", not(containsString("<script>"))))
            .andExpect(jsonPath("$.content", containsString("&lt;script&gt;")));
    }

    @Test
    void frontendAndSwaggerArePublic() throws Exception {
        mvc.perform(get("/index.html")).andExpect(status().isOk());
        mvc.perform(get("/dashboard.html")).andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
    }
}
