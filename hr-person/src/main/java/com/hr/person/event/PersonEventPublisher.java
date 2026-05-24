package com.hr.person.event;

import com.hr.person.entity.Person;
import com.hr.person.entity.PersonChange;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 人员事件发布器（RocketMQ）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PersonEventPublisher {

    // In production: inject RocketMQTemplate
    // private final RocketMQTemplate rocketMQTemplate;

    private static final String TOPIC_ONBOARDING = "hr-person-onboarding";
    private static final String TOPIC_RESIGNATION = "hr-person-resignation";
    private static final String TOPIC_CHANGE = "hr-person-change";

    public void publishOnboardingEvent(Person person) {
        Map<String, Object> event = buildEvent(person);
        event.put("eventType", "ONBOARDING");
        log.info("发布入职事件: personId={}, topic={}", person.getId(), TOPIC_ONBOARDING);
        // rocketMQTemplate.convertAndSend(TOPIC_ONBOARDING, event);
    }

    public void publishResignationEvent(Person person) {
        Map<String, Object> event = buildEvent(person);
        event.put("eventType", "RESIGNATION");
        log.info("发布离职事件: personId={}, topic={}", person.getId(), TOPIC_RESIGNATION);
        // rocketMQTemplate.convertAndSend(TOPIC_RESIGNATION, event);
    }

    public void publishChangeEvent(PersonChange change) {
        Map<String, Object> event = new HashMap<>();
        event.put("personId", change.getPersonId());
        event.put("changeType", change.getChangeType());
        event.put("effectiveDate", change.getEffectiveDate());
        event.put("timestamp", LocalDateTime.now());
        log.info("发布异动事件: personId={}, changeType={}, topic={}",
                change.getPersonId(), change.getChangeType(), TOPIC_CHANGE);
        // rocketMQTemplate.convertAndSend(TOPIC_CHANGE, event);
    }

    private Map<String, Object> buildEvent(Person person) {
        Map<String, Object> event = new HashMap<>();
        event.put("personId", person.getId());
        event.put("employeeNo", person.getEmployeeNo());
        event.put("name", person.getName());
        event.put("orgId", person.getOrgId());
        event.put("tenantId", person.getTenantId());
        event.put("timestamp", LocalDateTime.now());
        return event;
    }
}