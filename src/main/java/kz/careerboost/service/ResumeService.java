package kz.careerboost.service;

import kz.careerboost.dto.PreviewResponse;
import kz.careerboost.dto.ResumeRequest;
import kz.careerboost.dto.ResumeResponse;
import kz.careerboost.exception.NotFoundException;
import kz.careerboost.model.AppUser;
import kz.careerboost.model.Resume;
import kz.careerboost.model.Role;
import kz.careerboost.patterns.observer.ResumeChangedEvent;
import kz.careerboost.repository.ResumeRepository;
import kz.careerboost.repository.UserRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ResumeService {
    private final ResumeRepository resumes;
    private final UserRepository users;
    private final TemplateService templates;
    private final ApplicationEventPublisher events;

    public ResumeService(ResumeRepository resumes, UserRepository users,
                         TemplateService templates, ApplicationEventPublisher events) {
        this.resumes = resumes; this.users = users; this.templates = templates; this.events = events;
    }

    @Transactional
    public ResumeResponse create(ResumeRequest req, String email) {
        AppUser owner = users.findByEmail(email).orElseThrow(() -> new NotFoundException("User not found"));
        Resume r = resumes.save(new Resume(clean(req.title()), clean(req.fullName()), clean(req.email()),
            clean(req.summary()), clean(req.skills()), owner));
        events.publishEvent(new ResumeChangedEvent(r.getId(), email, ResumeChangedEvent.Action.CREATED));
        return toResponse(r);
    }

    /** Candidate: own resumes. Employer: every resume, optionally filtered by skill. */
    @Transactional(readOnly = true)
    public List<ResumeResponse> list(String email, Role role, String skill) {
        List<Resume> found;
        if (role == Role.EMPLOYER) {
            found = (skill == null || skill.isBlank())
                ? resumes.findAllByOrderByIdDesc()
                : resumes.findAllBySkillsContainingIgnoreCaseOrderByIdDesc(skill.trim()).stream()
                    .filter(r -> hasSkill(r, skill)).toList();
        } else {
            found = resumes.findAllByOwnerEmailOrderByIdDesc(email);
        }
        return found.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ResumeResponse get(Long id, String email, Role role) {
        return toResponse(findVisible(id, email, role));
    }

    @Transactional
    public ResumeResponse update(Long id, ResumeRequest req, String email) {
        Resume r = findOwned(id, email);
        r.setTitle(clean(req.title())); r.setFullName(clean(req.fullName())); r.setEmail(clean(req.email()));
        r.setSummary(clean(req.summary())); r.setSkills(clean(req.skills()));
        events.publishEvent(new ResumeChangedEvent(r.getId(), email, ResumeChangedEvent.Action.UPDATED));
        return toResponse(r);
    }

    @Transactional
    public void delete(Long id, String email) {
        Resume r = findOwned(id, email);
        resumes.delete(r);
        events.publishEvent(new ResumeChangedEvent(id, email, ResumeChangedEvent.Action.DELETED));
    }

    @Transactional(readOnly = true)
    public PreviewResponse preview(Long id, String template, String email, Role role) {
        Resume r = findVisible(id, email, role);
        String key = template == null || template.isBlank() ? "CLASSIC" : template.trim().toUpperCase();
        return new PreviewResponse(r.getId(), key, templates.preview(r, key));
    }

    private Resume findVisible(Long id, String email, Role role) {
        if (role == Role.EMPLOYER) {
            return resumes.findWithOwnerById(id).orElseThrow(() -> new NotFoundException("Resume not found"));
        }
        return findOwned(id, email);
    }

    private Resume findOwned(Long id, String email) {
        return resumes.findByIdAndOwnerEmail(id, email).orElseThrow(() -> new NotFoundException("Resume not found"));
    }

    private ResumeResponse toResponse(Resume r) {
        return new ResumeResponse(r.getId(), r.getTitle(), r.getFullName(), r.getEmail(),
            r.getSummary(), r.getSkills(), r.getOwner().getEmail());
    }

    /** "Java" matches "Java" and "Java EE", but not "JavaScript". */
    static boolean hasSkill(Resume r, String skill) {
        String q = skill.trim().toLowerCase();
        if (r.getSkills() == null) return false;
        for (String s : r.getSkills().split(",")) {
            String t = s.trim().toLowerCase();
            if (t.equals(q) || t.startsWith(q + " ")) return true;
        }
        return false;
    }

    private static String clean(String v) {
        if (v == null) return null;
        String t = v.trim();
        return t.isEmpty() ? null : t;
    }
}
