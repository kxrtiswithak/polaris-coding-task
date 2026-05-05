package com.example.dogs.domain;

import io.micronaut.data.annotation.Id;
import io.micronaut.data.annotation.MappedEntity;

@MappedEntity("leaving_reason")
public class LeavingReason {

    @Id
    private Short id;
    private String code;
    private String label;

    public Short getId() { return id; }
    public void setId(Short id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
}
