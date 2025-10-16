package com.jd.newnethp.diag.front.center.service.screenTool.domain.flow;

import lombok.Data;

/**
 * @ClassName AiFlowEdgeData
 * @Author gaoyanguo3
 * @Description 编排流程的边
 * @Date 20:23 2025/5/29
 **/
@Data
public class AiFlowEdgeData {


    private String source;

    private String target;

    private AiFlowEdgeCondition condition;

    private String status;

    private String mergeType = "any";

    private String group;


}
