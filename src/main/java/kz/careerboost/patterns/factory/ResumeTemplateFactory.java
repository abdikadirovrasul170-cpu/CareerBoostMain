package kz.careerboost.patterns.factory;

import kz.careerboost.patterns.strategy.ResumeTemplateStrategy;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Factory: returns the {@link ResumeTemplateStrategy} registered under a template key.
 * Spring injects every strategy bean keyed by its bean name (CLASSIC, MODERN, ...).
 */
@Component
public class ResumeTemplateFactory {
    public static final String DEFAULT = "CLASSIC";
    private final Map<String, ResumeTemplateStrategy> strategies;

    public ResumeTemplateFactory(Map<String, ResumeTemplateStrategy> strategies) {
        this.strategies = Map.copyOf(strategies);
    }

    public ResumeTemplateStrategy getTemplate(String type) {
        String key = type == null || type.isBlank() ? DEFAULT : type.trim().toUpperCase();
        ResumeTemplateStrategy strategy = strategies.get(key);
        if (strategy == null) throw new IllegalArgumentException("Unknown template: " + type);
        return strategy;
    }

    public List<String> available() {
        return strategies.keySet().stream().sorted().toList();
    }
}
