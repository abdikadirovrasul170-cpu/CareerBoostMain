package kz.careerboost.patterns.factory;

import kz.careerboost.patterns.strategy.*;
import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class ResumeTemplateFactoryTest {
    private ResumeTemplateFactory factory() {
        return new ResumeTemplateFactory(Map.of("CLASSIC", new ClassicTemplateStrategy(), "MODERN", new ModernTemplateStrategy()));
    }
    @Test void returnsClassic() { assertInstanceOf(ClassicTemplateStrategy.class, factory().getTemplate("CLASSIC")); }
    @Test void returnsModern() { assertInstanceOf(ModernTemplateStrategy.class, factory().getTemplate("MODERN")); }
    @Test void defaultsToClassicWhenNull() { assertInstanceOf(ClassicTemplateStrategy.class, factory().getTemplate(null)); }
    @Test void ignoresCase() { assertInstanceOf(ModernTemplateStrategy.class, factory().getTemplate("modern")); }
    @Test void unknownTemplateThrows() { assertThrows(IllegalArgumentException.class, () -> factory().getTemplate("GOLD")); }
}
