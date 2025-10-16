package com.jd.newnethp.diag.front.center.service.rpc.content.domain;

import com.jd.newnethp.diag.front.center.service.rpc.content.impl.AlgorithmRecommendContentDTO;
import lombok.Data;

import java.util.Set;
import java.util.List;

@Data
public class AlgorithmRecommendContentResultDTO {

    private Integer recommendSize;
    private Integer recommendCount;
    private String logId;
    private Set<String> reportABSet;
    private List<AlgorithmRecommendContentDTO> recommends;
}
