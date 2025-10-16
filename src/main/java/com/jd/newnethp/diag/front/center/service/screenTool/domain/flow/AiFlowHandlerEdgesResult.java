package com.jd.newnethp.diag.front.center.service.screenTool.domain.flow;

import java.util.List;

public class AiFlowHandlerEdgesResult {

    private  List<AiFlowEdgeData> commonEdges;
    private  List<AiFlowEdgeData> recursiveEdges;


    public AiFlowHandlerEdgesResult(List<AiFlowEdgeData> commonEdges, List<AiFlowEdgeData> recursiveEdges) {
        this.commonEdges = commonEdges;
        this.recursiveEdges = recursiveEdges;
    }


    public List<AiFlowEdgeData> getCommonEdges() {
        return commonEdges;
    }

    public void setCommonEdges(List<AiFlowEdgeData> commonEdges) {
        this.commonEdges = commonEdges;
    }

    public List<AiFlowEdgeData> getRecursiveEdges() {
        return recursiveEdges;
    }

    public void setRecursiveEdges(List<AiFlowEdgeData> recursiveEdges) {
        this.recursiveEdges = recursiveEdges;
    }
}
