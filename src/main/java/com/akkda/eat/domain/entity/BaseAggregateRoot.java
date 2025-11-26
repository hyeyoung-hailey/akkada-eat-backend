package com.akkda.eat.domain.entity;

import com.akkda.eat.domain.event.DomainEvent;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Transient;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@MappedSuperclass
@Getter
public abstract class BaseAggregateRoot extends BaseEntity {
    
    @Transient
    private final List<DomainEvent> domainEvents = new ArrayList<>();
    
    protected void addDomainEvent(DomainEvent event) {
        this.domainEvents.add(event);
    }
    
    public List<DomainEvent> getDomainEvents() {
        return Collections.unmodifiableList(domainEvents);
    }
    
    public void clearDomainEvents() {
        this.domainEvents.clear();
    }
    
    public boolean hasDomainEvents() {
        return !this.domainEvents.isEmpty();
    }
}
