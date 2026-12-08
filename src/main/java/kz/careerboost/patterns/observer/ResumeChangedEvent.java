package kz.careerboost.patterns.observer;

/** Observer pattern: event published by ResumeService whenever a resume changes. */
public record ResumeChangedEvent(Long resumeId, String ownerEmail, Action action) {
    public enum Action { CREATED, UPDATED, DELETED }
}
