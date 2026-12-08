package kz.careerboost.patterns.strategy;

import kz.careerboost.model.Resume;
import org.springframework.web.util.HtmlUtils;

import java.util.Arrays;
import java.util.List;

/**
 * Strategy: one way of rendering a resume as an HTML fragment.
 * All user text is HTML-escaped, so the result is safe to insert into a page.
 */
public interface ResumeTemplateStrategy {
    String render(Resume resume);

    static String esc(String v) { return v == null || v.isBlank() ? "" : HtmlUtils.htmlEscape(v.trim()); }

    static List<String> skills(String skills) {
        if (skills == null || skills.isBlank()) return List.of();
        return Arrays.stream(skills.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }
}
