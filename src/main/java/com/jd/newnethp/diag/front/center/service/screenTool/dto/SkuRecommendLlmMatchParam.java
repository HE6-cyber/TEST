package com.jd.newnethp.diag.front.center.service.screenTool.dto;

import lombok.Data;
import java.io.Serializable;

@Data
public class SkuRecommendLlmMatchParam implements Serializable {
    private String skuid;
    private String productInformation;
}
