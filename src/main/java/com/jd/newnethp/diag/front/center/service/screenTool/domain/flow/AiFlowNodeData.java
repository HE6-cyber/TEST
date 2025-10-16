package com.jd.newnethp.diag.front.center.service.screenTool.domain.flow;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName AiFlowNodeData
 * @Author gaoyanguo3
 * @Description 编排流程的节点
 * @Date 20:22 2025/5/29
 **/
@Data
public class AiFlowNodeData implements Serializable {
    /**
     * 节点，一般是vega脚本
     */
    private String node;
    /**
     * 节点Id
     */
    private String nodeId;
    /**
     * 节点类型
     */
    private String type;
    /**
     * 节点描述
     */
    private String desc;
    /**
     * node的标签，主要用于在一个编排中，重复调用一个相同的脚本节点，放置上下文的时候的key
     */
    private String nodeTag;

    private Boolean  isEntry = false;
}
