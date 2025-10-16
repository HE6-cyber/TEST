package com.jd.newnethp.diag.front.center.service.screenTool.util;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.flow.AiFlowEdgeData;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.flow.AiFlowHandlerEdgesResult;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.flow.AiFlowNodeData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @ClassName ChatbotFlowBasicConvertUtils
 * @Author gaoyanguo3
 * @Description
 * @Date 15:18 2025/5/30
 **/

@Slf4j
public class ChatbotFlowBasicConvertUtils {

    /**
     * 初始化边节点的status
     * @param edges
     * @return
     */
    public static List<AiFlowEdgeData> initWorkflowEdgeStatus(List<Map<String,String>> edges ){
        if (CollectionUtils.isEmpty(edges)){
            return new ArrayList<>();
        }
        List<AiFlowEdgeData> workflowEdges =new ArrayList<>();
        AiFlowEdgeData edge;
        for (Map<String, String> e : edges) {
            edge = JsonUtil.parseObject(JsonUtil.toJSONString(e),AiFlowEdgeData.class);
            edge.setStatus("waiting");
            workflowEdges.add(edge);
        }
        return workflowEdges;
    }




    /**
     * 将node节点的数据转为 AiFlowNodeData
     * @param nodes
     * @return
     */
    public static List<AiFlowNodeData>  convertMapToNodeDataEntity(List<Map<String, Object>> nodes){
        if (CollectionUtils.isEmpty(nodes)){
            return new ArrayList<>();
        }
        List<AiFlowNodeData> workflowBaseNodeDataList =new ArrayList<>();
        AiFlowNodeData  baseNodeData;
        for (Map<String, Object> node : nodes) {
            baseNodeData = JsonUtil.parseObject(JsonUtil.toJSONString(node),AiFlowNodeData.class);
            workflowBaseNodeDataList.add(baseNodeData);
        }
        return workflowBaseNodeDataList;
    }



    /**
     * 获取默认的起始节点的id
     * @param nodes
     * @return
     */
    public static List<String> getDefaultEntryNodeIds(List<AiFlowNodeData> nodes){
        List<String>  entryNodeList = Arrays.asList("start");
        return  nodes.stream().filter(a->entryNodeList.contains(a.getType())).map(AiFlowNodeData::getNodeId).collect(Collectors.toList());
    }


    public static void getNodes2RuntimeNodes(List<AiFlowNodeData> nodes, List<String> entryNodeIds){
        for (AiFlowNodeData node : nodes) {
            node.setIsEntry(entryNodeIds.contains(node.getNodeId()));
        }
    }


    public static   List<AiFlowNodeData>  filterEntryNodes(List<AiFlowNodeData> nodes){
        List<AiFlowNodeData> collect = nodes.stream().filter(AiFlowNodeData::getIsEntry).collect(Collectors.toList());
        return collect;
    }


    public static String   checkNodeRunStatus(AiFlowNodeData currentNode, List<AiFlowEdgeData>  allEdges){
        log.info("ChatbotFlowBasicConvertUtils.checkNodeRunStatus====>currentNode---nodeId={},nodeType={}",currentNode.getNodeId(),currentNode.getType());
        // 找到所有入边
        List<AiFlowEdgeData> inEdges = allEdges.stream()
                .filter(e -> Objects.equals(e.getTarget(), currentNode.getNodeId()))
                .collect(Collectors.toList());
        if (inEdges.isEmpty()) return "run";

        // 分组：all型和any型入边
        List<AiFlowEdgeData> allEdgesType = inEdges.stream()
                .filter(e -> "all".equalsIgnoreCase(e.getMergeType()))
                .collect(Collectors.toList());
        log.info("ChatbotFlowBasicConvertUtils.checkNodeRunStatus====>allEdgesType={} ",JsonUtil.toJSONString(allEdgesType));

        List<AiFlowEdgeData> anyEdgesType = inEdges.stream()
                .filter(e -> "any".equalsIgnoreCase(e.getMergeType()))
                .collect(Collectors.toList());

        log.info("ChatbotFlowBasicConvertUtils.checkNodeRunStatus====>anyEdgesType={} ",JsonUtil.toJSONString(anyEdgesType));

        // 分组时给group为空的分配默认值
        Map<String, List<AiFlowEdgeData>> groupMap = allEdgesType.stream()
                .collect(Collectors.groupingBy(e -> {
                    String group = e.getGroup();
                    return (group == null || group.trim().isEmpty()) ? "__default__" : group;
                }));
        // 只要有一个组全部不是waiting，则可执行
        boolean allTypeReady = allEdgesType.isEmpty() ||
                groupMap.values().stream().anyMatch(
                        groupEdges -> groupEdges.stream().allMatch(e -> !"waiting".equals(e.getStatus()))
                );



        // any型：只要有一条active即可激活
        boolean anyTypeReady = !anyEdgesType.isEmpty() &&
                anyEdgesType.stream().anyMatch(e -> "active".equals(e.getStatus()));

        // 只要有一种方式ready即可
        if (allTypeReady || anyTypeReady) {
            return "run";
        }

        // 如果所有入边都skipped，也可以直接skip
        if (inEdges.stream().allMatch(e -> "skipped".equals(e.getStatus()))) {
            return "skip";
        }
        return "wait";

    }


    public static AiFlowHandlerEdgesResult splitEdges2WorkflowEdges(List<AiFlowEdgeData> edges, List<AiFlowEdgeData> allEdges, AiFlowNodeData currentNode) {
        List<AiFlowEdgeData> commonEdges = new ArrayList<>();
        List<AiFlowEdgeData> recursiveEdges = new ArrayList<>();

        for (AiFlowEdgeData edge : edges) {
            if (checkIsCurrentNode(edge, allEdges, currentNode)) {
                recursiveEdges.add(edge);
            } else {
                commonEdges.add(edge);
            }
        }

        return new AiFlowHandlerEdgesResult(commonEdges, recursiveEdges);
    }


    private static boolean checkIsCurrentNode(AiFlowEdgeData edge, List<AiFlowEdgeData> allEdges, AiFlowNodeData currentNode) {
        AiFlowEdgeData sourceEdge = allEdges.stream()
                .filter(item -> item.getTarget().equals(edge.getSource()))
                .findFirst()
                .orElse(null);

        if (sourceEdge == null) return false;
        if (sourceEdge.getSource().equals(currentNode.getNodeId())) return true;
        return checkIsCurrentNode(sourceEdge, allEdges, currentNode);
    }


    public  static  void  nodeRunFinish(AiFlowNodeData node, List<AiFlowEdgeData> edgesList){
        List<AiFlowEdgeData> edges = edgesList.stream()
                .filter(item -> item.getTarget().equals(node.getNodeId()))
                .collect(Collectors.toList());

        for (AiFlowEdgeData item : edges) {
            item.setStatus("waiting");
        }
    }







}
