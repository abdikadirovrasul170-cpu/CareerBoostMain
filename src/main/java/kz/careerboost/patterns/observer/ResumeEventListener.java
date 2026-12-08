package kz.careerboost.patterns.observer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Observer: reacts to {@link ResumeChangedEvent}. Runs only after the transaction commits,
 * so a rolled-back change is never reported.
 */
@Component
public class ResumeEventListener {
    private static final Logger log = LoggerFactory.getLogger(ResumeEventListener.class);

    @TransactionalEventListener(fallbackExecution = true)
    public void onResumeChanged(ResumeChangedEvent event) {
        log.info("Observer: resume {} {} by {}", event.resumeId(), event.action(), event.ownerEmail());
    }
}
