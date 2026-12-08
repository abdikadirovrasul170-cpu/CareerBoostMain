package kz.careerboost.controller;

import jakarta.validation.Valid;
import kz.careerboost.dto.PreviewResponse;
import kz.careerboost.dto.ResumeRequest;
import kz.careerboost.dto.ResumeResponse;
import kz.careerboost.model.Role;
import kz.careerboost.service.ResumeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Resumes", description = "Resume CRUD, search and template preview")
@RestController
@RequestMapping("/api/resumes")
public class ResumeController {
    private final ResumeService service;

    public ResumeController(ResumeService service) { this.service = service; }

    @Operation(summary = "Create a resume (CANDIDATE)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResumeResponse create(@Valid @RequestBody ResumeRequest req, Authentication auth) {
        return service.create(req, auth.getName());
    }

    /** CANDIDATE gets own resumes; EMPLOYER gets all resumes (optional ?skill=Java filter). */
    @Operation(summary = "List resumes: own for CANDIDATE, all for EMPLOYER")
    @GetMapping
    @PreAuthorize("hasAnyRole('CANDIDATE','EMPLOYER')")
    public List<ResumeResponse> list(@RequestParam(required = false) String skill, Authentication auth) {
        return service.list(auth.getName(), roleOf(auth), skill);
    }

    @Operation(summary = "Get one resume")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CANDIDATE','EMPLOYER')")
    public ResumeResponse get(@PathVariable Long id, Authentication auth) {
        return service.get(id, auth.getName(), roleOf(auth));
    }

    /** Renders a resume with the chosen template (Strategy selected by Factory). */
    @Operation(summary = "Render a resume with a template (Strategy + Factory)")
    @GetMapping("/{id}/preview")
    @PreAuthorize("hasAnyRole('CANDIDATE','EMPLOYER')")
    public PreviewResponse preview(@PathVariable Long id,
                                   @RequestParam(defaultValue = "CLASSIC") String template,
                                   Authentication auth) {
        return service.preview(id, template, auth.getName(), roleOf(auth));
    }

    @Operation(summary = "Update own resume (CANDIDATE)")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResumeResponse update(@PathVariable Long id, @Valid @RequestBody ResumeRequest req, Authentication auth) {
        return service.update(id, req, auth.getName());
    }

    @Operation(summary = "Delete own resume (CANDIDATE)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('CANDIDATE')")
    public void delete(@PathVariable Long id, Authentication auth) {
        service.delete(id, auth.getName());
    }

    private static Role roleOf(Authentication auth) {
        boolean employer = auth.getAuthorities().stream()
            .anyMatch(a -> "ROLE_EMPLOYER".equals(a.getAuthority()));
        return employer ? Role.EMPLOYER : Role.CANDIDATE;
    }
}
