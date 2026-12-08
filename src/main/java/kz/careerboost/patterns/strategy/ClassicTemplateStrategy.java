package kz.careerboost.patterns.strategy;

import kz.careerboost.model.Resume;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

import static kz.careerboost.patterns.strategy.ResumeTemplateStrategy.esc;

/** Classic layout: centred header, serif typography, plain sections. */
@Component("CLASSIC")
public class ClassicTemplateStrategy implements ResumeTemplateStrategy {
    @Override
    public String render(Resume r) {
        String skills = ResumeTemplateStrategy.skills(r.getSkills()).stream()
            .map(ResumeTemplateStrategy::esc).collect(Collectors.joining(" · "));
        return "<article class=\"tpl tpl-classic\">"
            + "<header><h1>" + esc(r.getFullName()) + "</h1>"
            + "<p class=\"role\">" + esc(r.getTitle()) + "</p>"
            + (r.getEmail() == null ? "" : "<p class=\"contact\">" + esc(r.getEmail()) + "</p>")
            + "</header>"
            + "<section><h2>Өзім туралы</h2><p>" + or(esc(r.getSummary())) + "</p></section>"
            + "<section><h2>Дағдылар</h2><p>" + or(skills) + "</p></section>"
            + "</article>";
    }

    private static String or(String v) { return v.isEmpty() ? "—" : v; }
}
