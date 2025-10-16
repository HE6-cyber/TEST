package com.jd.newnethp.diag.front.center.service.rpc.content.impl;

import lombok.Data;

import java.util.Set;

@Data
public class AlgorithmRecommendContentDTO {

    private String modelScore;
    private String recallType;
    private String recommendKey;
}
