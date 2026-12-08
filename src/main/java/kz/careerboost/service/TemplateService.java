package kz.careerboost.service;

import kz.careerboost.model.Resume;
import kz.careerboost.patterns.factory.ResumeTemplateFactory;
import org.springframework.stereotype.Service;

@Service
public class TemplateService {
    private final ResumeTemplateFactory factory;
    public TemplateService(ResumeTemplateFactory factory) { this.factory=factory; }
    public String preview(Resume resume, String template) { return factory.getTemplate(template).render(resume); }
}
