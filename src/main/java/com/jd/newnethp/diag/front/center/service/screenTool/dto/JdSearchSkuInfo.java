package com.jd.newnethp.diag.front.center.service.screenTool.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class JdSearchSkuInfo implements Serializable {

    private String skuid;
    private String warename;
    private String imageurl;
    private String good;
    private String commentcount_fuzzy;
    private String catid;
    private String cid1;
    private String cid2;
}

