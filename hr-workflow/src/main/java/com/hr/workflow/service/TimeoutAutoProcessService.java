package com.hr.workflow.service;

public interface TimeoutAutoProcessService {
    void checkAndProcessTimeouts();
    void processTimeoutNode(String instanceNo, String nodeKey);
    void remindTimeoutApprovers(String instanceNo, String nodeKey);
    void autoProcessTimeout(String instanceNo, String nodeKey, String action);
    void escalateTimeout(String instanceNo, String nodeKey, String escalationTarget);
}