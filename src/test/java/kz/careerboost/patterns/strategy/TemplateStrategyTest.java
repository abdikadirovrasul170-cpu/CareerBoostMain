package kz.careerboost.patterns.strategy;

import kz.careerboost.model.Resume;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TemplateStrategyTest {
    private final Resume resume = new Resume("Java Developer", "Aruzhan", "a@test.com", "Java dev", "Java", null);
    @Test void classicTemplateContainsName() { assertTrue(new ClassicTemplateStrategy().render(resume).contains("Aruzhan")); }
    @Test void classicTemplateContainsTitle() { assertTrue(new ClassicTemplateStrategy().render(resume).contains("Java Developer")); }
    @Test void modernTemplateContainsName() { assertTrue(new ModernTemplateStrategy().render(resume).contains("Aruzhan")); }
    @Test void modernTemplateContainsTitle() { assertTrue(new ModernTemplateStrategy().render(resume).contains("Java Developer")); }
    @Test void classicAndModernAreDifferent() { assertNotEquals(new ClassicTemplateStrategy().render(resume), new ModernTemplateStrategy().render(resume)); }
}
