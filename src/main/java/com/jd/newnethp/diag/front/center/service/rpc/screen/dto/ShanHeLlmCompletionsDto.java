package com.jd.newnethp.diag.front.center.service.rpc.screen.dto;

import java.util.List;

public class ShanHeLlmCompletionsDto {


    private String id;

    private Long created;

    private String model;

    private ShanHeLlmUsageDto usage;

    private List<ShanHeLlmChoiceDto> choices;

    private String system_fingerprint;

    private String object;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Long getCreated() {
        return created;
    }

    public void setCreated(Long created) {
        this.created = created;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public ShanHeLlmUsageDto getUsage() {
        return usage;
    }

    public void setUsage(ShanHeLlmUsageDto usage) {
        this.usage = usage;
    }

    public List<ShanHeLlmChoiceDto> getChoices() {
        return choices;
    }

    public void setChoices(List<ShanHeLlmChoiceDto> choices) {
        this.choices = choices;
    }

    public String getSystem_fingerprint() {
        return system_fingerprint;
    }

    public void setSystem_fingerprint(String system_fingerprint) {
        this.system_fingerprint = system_fingerprint;
    }

    public String getObject() {
        return object;
    }

    public void setObject(String object) {
        this.object = object;
    }
}
