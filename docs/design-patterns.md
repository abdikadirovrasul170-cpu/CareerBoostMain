# Design Patterns in CareerBoost

## Used
1. Strategy — `ResumeTemplateStrategy` with Classic and Modern implementations. It changes resume rendering behavior at runtime; used by `GET /api/resumes/{id}/preview?template=...`.
2. Factory Method / Simple Factory-style creator — `ResumeTemplateFactory` selects a strategy by template key and lists available keys for `GET /api/templates`. Strict GoF Factory Method would normally use creator subclasses; this implementation is a small factory registry.
3. Observer — `ResumeService` publishes `ResumeChangedEvent`; `ResumeEventListener` receives it with `@TransactionalEventListener`, i.e. only after the change is committed.

## Not implemented
- Adapter: no incompatible legacy/external API is integrated.
- Decorator: no dynamic wrapping of resume behavior is required yet.
- State: no complex state lifecycle exists in the current scope.
- Command: API operations are handled directly by services/controllers.
- Singleton: Spring beans are singleton-scoped by default, but no custom Singleton pattern class is written.
