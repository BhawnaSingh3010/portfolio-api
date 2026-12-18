package com.bhawna.portfolio;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Full-stack tests: real Spring context, Flyway on H2, security filter chain, cache and seed data. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD) // fresh DB + login counters per test
class PortfolioApiIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Test
    void publicPortfolioServesSeededContentWithEtag() throws Exception {
        mvc.perform(get("/api/v1/portfolio"))
                .andExpect(status().isOk())
                .andExpect(header().exists("ETag"))
                .andExpect(jsonPath("$.profile.fullName").value("Bhawna Singh"))
                .andExpect(jsonPath("$.profile.experienceYears").value("~3"))
                .andExpect(jsonPath("$.projects.length()").value(2))
                .andExpect(jsonPath("$.skillGroups[1].skills", hasItem("Distributed Systems")))
                .andExpect(jsonPath("$.resume.available").value(true));
    }

    @Test
    void publicResumeDownloadsThePdf() throws Exception {
        mvc.perform(get("/api/v1/resume"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string("Content-Disposition",
                        org.hamcrest.Matchers.containsString("Bhawna_Singh_Resume.pdf")));
    }

    @Test
    void corsAllowsTheGithubPagesOriginOnly() throws Exception {
        mvc.perform(get("/api/v1/portfolio").header("Origin", "https://bhawnasingh3010.github.io"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://bhawnasingh3010.github.io"));
        mvc.perform(get("/api/v1/portfolio").header("Origin", "https://evil.example"))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminApiRejectsMissingAndForgedTokens() throws Exception {
        mvc.perform(get("/api/v1/admin/projects")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/admin/projects").header("Authorization", "Bearer not-a-real-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void wrongPasswordIsRejectedAndRepeatedFailuresAreRateLimited() throws Exception {
        String bad = "{\"username\":\"admin\",\"password\":\"wrong-password\"}";
        for (int i = 0; i < 3; i++) {
            mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content(bad))
                    .andExpect(status().isUnauthorized());
        }
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content(bad))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"));
    }

    @Test
    void adminEditsAreVisibleOnThePublicApiImmediately() throws Exception {
        String token = login();

        // Create a project: the cached public response must be evicted and rebuilt.
        mvc.perform(get("/api/v1/portfolio")).andExpect(status().isOk()); // warm the cache
        String created = mvc.perform(post("/api/v1/admin/projects")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Portfolio API","summary":"Headless CMS","status":"LIVE","visible":true,
                                 "sortOrder":3,"metrics":[{"value":"1","label":"API call per page"}],
                                 "highlights":["Spring Boot 4"],"tags":["Java","Spring Boot"]}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(created, "$.id");

        mvc.perform(get("/api/v1/portfolio"))
                .andExpect(jsonPath("$.projects.length()").value(3))
                .andExpect(jsonPath("$.projects[2].title").value("Portfolio API"))
                .andExpect(jsonPath("$.projects[2].metrics[0].label").value("API call per page"));

        // Hiding it removes it from the public site but keeps it in the admin list.
        mvc.perform(put("/api/v1/admin/projects/" + id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Portfolio API\",\"visible\":false,\"sortOrder\":3}"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/portfolio"))
                .andExpect(jsonPath("$.projects[*].title", not(hasItem("Portfolio API"))));
        mvc.perform(get("/api/v1/admin/projects").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$[*].title", hasItem("Portfolio API")));

        mvc.perform(delete("/api/v1/admin/projects/" + id).header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        mvc.perform(delete("/api/v1/admin/projects/" + id).header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void profileUpdateIsValidatedAndApplied() throws Exception {
        String token = login();
        mvc.perform(put("/api/v1/admin/profile")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"\",\"headline\":\"x\",\"linkedinUrl\":\"javascript:alert(1)\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.fullName").exists())
                .andExpect(jsonPath("$.errors.linkedinUrl").exists());

        mvc.perform(put("/api/v1/admin/profile")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Bhawna Singh\",\"headline\":\"Senior Java Developer\","
                                + "\"experienceYears\":\"3+\",\"openToWork\":true,\"typedPhrases\":[\"REST APIs\"]}"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/portfolio"))
                .andExpect(jsonPath("$.profile.headline").value("Senior Java Developer"))
                .andExpect(jsonPath("$.profile.typedPhrases[0]").value("REST APIs"));
    }

    @Test
    void resumeUploadAcceptsOnlyRealPdfs() throws Exception {
        String token = login();
        mvc.perform(multipart("/api/v1/admin/resume")
                        .file(new MockMultipartFile("file", "resume.pdf", "application/pdf", "not a pdf".getBytes()))
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());

        mvc.perform(multipart("/api/v1/admin/resume")
                        .file(new MockMultipartFile("file", "../New \"Resume\".pdf", "application/pdf",
                                "%PDF-1.7 test".getBytes()))
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileName").value("New _Resume_.pdf"));
        mvc.perform(get("/api/v1/portfolio"))
                .andExpect(jsonPath("$.resume.fileName").value("New _Resume_.pdf"));
    }

    private String login() throws Exception {
        String body = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"test-password-123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.accessToken");
    }
}
