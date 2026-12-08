package kz.careerboost.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import kz.careerboost.patterns.factory.ResumeTemplateFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Templates")
@SecurityRequirements
@RestController
@RequestMapping("/api/templates")
public class TemplateController {
    private final ResumeTemplateFactory factory;

    public TemplateController(ResumeTemplateFactory factory) { this.factory = factory; }

    /** Template keys come from the registered strategies, so a new strategy appears here automatically. */
    @Operation(summary = "Available resume templates")
    @GetMapping
    public List<String> available() { return factory.available(); }
}
