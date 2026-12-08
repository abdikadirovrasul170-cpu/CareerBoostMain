package kz.careerboost.patterns.strategy;

import kz.careerboost.model.Resume;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

import static kz.careerboost.patterns.strategy.ResumeTemplateStrategy.esc;

/** Modern layout: coloured sidebar with contacts and skill tags, job title as headline. */
@Component("MODERN")
public class ModernTemplateStrategy implements ResumeTemplateStrategy {
    @Override
    public String render(Resume r) {
        String tags = ResumeTemplateStrategy.skills(r.getSkills()).stream()
            .map(s -> "<span class=\"tag\">" + esc(s) + "</span>").collect(Collectors.joining());
        String name = esc(r.getFullName());
        String initials = name.isEmpty() ? "?" : initials(r.getFullName());
        return "<article class=\"tpl tpl-modern\">"
            + "<aside><div class=\"avatar\">" + initials + "</div>"
            + "<h3>Байланыс</h3><p>" + (r.getEmail() == null ? "—" : esc(r.getEmail())) + "</p>"
            + "<h3>Дағдылар</h3><div class=\"tags\">" + (tags.isEmpty() ? "—" : tags) + "</div></aside>"
            + "<main><p class=\"kicker\">" + name + "</p>"
            + "<h1>" + esc(r.getTitle()) + "</h1>"
            + "<h2>Өзім туралы</h2><p>" + (esc(r.getSummary()).isEmpty() ? "—" : esc(r.getSummary())) + "</p></main>"
            + "</article>";
    }

    private static String initials(String fullName) {
        StringBuilder sb = new StringBuilder();
        for (String part : fullName.trim().split("\\s+")) {
            if (!part.isEmpty() && sb.length() < 2) sb.appendCodePoint(part.codePointAt(0));
        }
        return esc(sb.toString().toUpperCase());
    }
}
