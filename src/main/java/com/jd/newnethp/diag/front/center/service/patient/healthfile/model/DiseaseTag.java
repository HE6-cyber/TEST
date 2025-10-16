package com.jd.newnethp.diag.front.center.service.patient.healthfile.model;


public class DiseaseTag {
    private Long id;
    
    private String Name;
    /**
     * 渠道，互医的为3--有疑问找刘继帅
     */
    private Integer channel;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return Name;
    }

    public void setName(String name) {
        Name = name;
    }

    public Integer getChannel() {
        return channel;
    }

    public void setChannel(Integer channel) {
        this.channel = channel;
    }
}
