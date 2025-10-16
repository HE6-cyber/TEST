package com.jd.newnethp.diag.front.center.service.patient.evaluation.domain;

import java.util.List;

public class InsureType {

    private String code;

    private String name;

    private List<InsureType> options;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<InsureType> getOptions() {
        return options;
    }

    public void setOptions(List<InsureType> options) {
        this.options = options;
    }
}
