package com.aotr.service;

public interface AuditEventPublisher {

    void publish(String eventType, String subject);
}
