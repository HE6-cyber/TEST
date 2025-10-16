package com.jd.newnethp.diag.front.center.service.screenTool.sse.flow.impl;

import cn.hutool.core.map.MapUtil;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.nethp.log.core.utils.TraceUtils;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.flow.AiFlowEdgeCondition;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.flow.AiFlowEdgeData;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.flow.AiFlowNodeData;
import com.jd.newnethp.diag.front.center.service.screenTool.holder.ChatBotMonitorContextHolder;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.flow.ChatbotFlowOrchestrationExecutionService;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotFlowBasicConvertUtils;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

/**
 * @ClassName ChatbotFlowOrchestrationExecutionServiceImpl
 * @Author gaoyanguo3
 * @Description
 * @Date 14:41 2025/5/30
 **/
@Service
@Slf4j
public class ChatbotFlowOrchestrationExecutionServiceImpl implements ChatbotFlowOrchestrationExecutionService {
    /**
     * 监控提报
     */
    private static final BusinessMonitor monitor = BusiLoggerFactory.getLogger();


    @Autowired
    private VegaService vegaService;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private ExecutorService aiStreamChatBusinessTTLThreadPoolTaskExecutor;






    @Override
    public void chatBotFlowProcess(Map<String, Object> processParam) {
        log.info("ChatbotFlowOrchestrationExecutionServiceImpl.chatBotFlowProcess  start");
        StreamEventSourceListener listener = (StreamEventSourceListener) processParam.get("chatbotSseListener");
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) processParam.get("flowContext");
        ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
        try {
            Long screenItemId = screenItemInfo.getScreenItemId();

            // 获取ducc配置的流程的配置信息
            String flowJsonConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemId_flow_config_" + screenItemId);
            if (StringUtil.isBlank(flowJsonConfig)){
                log.error("ChatbotFlowOrchestrationExecutionServiceImpl.chatBotFlowProcess.flowJsonConfig为空 screenItemId={}",screenItemId);
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            Map<String, Object> graphData = JsonUtil.parseObject(flowJsonConfig,Map.class);
            if (!graphData.containsKey("nodes") ||!graphData.containsKey("edges")){
                log.error("ChatbotFlowOrchestrationExecutionServiceImpl.chatBotFlowProcess==>flowGraph 节点或者连线信息异常");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            //所有的节点
            List<Map<String,Object>> allNodes = (List<Map<String, Object>>) graphData.get("nodes");
            //所有的边
            List<Map<String, String>> allEdges = (List<Map<String, String>>) graphData.get("edges");

            List<AiFlowEdgeData>    edges = ChatbotFlowBasicConvertUtils.initWorkflowEdgeStatus(allEdges);

            List<AiFlowNodeData>    nodes = ChatbotFlowBasicConvertUtils.convertMapToNodeDataEntity(allNodes);

            // check nodes and edges
            if (CollectionUtil.isEmpty(edges)||CollectionUtil.isEmpty(nodes)){
                log.error("ChatbotFlowOrchestrationExecutionServiceImpl.chatBotFlowProcess==>flowGraph 节点或者连线信息异常,没有数据");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            List<String> entryNodeIds = ChatbotFlowBasicConvertUtils.getDefaultEntryNodeIds(nodes);
            log.info("ChatbotFlowOrchestrationExecutionServiceImpl.chatBotFlowProcess entryNodeIds={}",JsonUtil.toJSONString(entryNodeIds));
            if (CollectionUtil.isEmpty(entryNodeIds)){
                log.error("ChatbotFlowOrchestrationExecutionServiceImpl.chatBotFlowProcess==>flowGraph 节点或者连线信息异常,start节点没有配置");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            // 给节点设置上 isEntry属性
            ChatbotFlowBasicConvertUtils.getNodes2RuntimeNodes(nodes,entryNodeIds);

            List<AiFlowNodeData>  entryNodes = ChatbotFlowBasicConvertUtils.filterEntryNodes(nodes);

            processParam.put("executedNodeIds", ConcurrentHashMap.newKeySet());
            log.info("ChatbotFlowOrchestrationExecutionServiceImpl.chatBotFlowProcess={}",JsonUtil.toJSONString(processParam));
            checkNodeCanRun(entryNodes,edges,nodes,processParam).get();

            Map<String,Object>  monitorMap = ChatBotMonitorContextHolder.getMonitorInfo();
            if (MapUtil.isNotEmpty(monitorMap)){
                Map intentResult= processContext.getCompResult(RobotConstants.INTENT_IDENTITY_RESULT_KEY,Map.class);
                if (Objects.nonNull(intentResult)){
                    monitorMap.put("intentResult",intentResult);
                }
            }
        }catch (Throwable ex){
            log.error("ChatbotFlowOrchestrationExecutionServiceImpl.chatBotFlowProcess ex",ex);
            listener.onEndEvent();
        }finally {
            if (!listener.haveEnd()){
                listener.onEndEvent();
            }
            log.info("ChatbotFlowOrchestrationExecutionServiceImpl.chatBotFlowProcess finished");
        }
    }






    CompletableFuture<Void> checkNodeCanRun(List<AiFlowNodeData> entryNodes, List<AiFlowEdgeData> edges, List<AiFlowNodeData> nodes,Map<String,Object> processParamMap) {
        log.info("ChatbotFlowOrchestrationExecutionServiceImpl.checkNodeCanRun===>entryNodes={}", JsonUtil.toJSONString(entryNodes));
        List<CompletableFuture<Map<String,Object>>> futures = entryNodes.stream()
                .map(node -> {
                    return processNodeAsync(node, edges,processParamMap);
                })
                .collect(Collectors.toList());

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenCompose(voidResult -> {
                    List<Map<String,Object>> flatResults = futures.stream()
                            .map(f -> f.join())
                            .filter(Objects::nonNull)
                            .collect(Collectors.toList());

                    if (flatResults.isEmpty()) {
                        return CompletableFuture.completedFuture(null);
                    }

                    Map<String, AiFlowNodeData> allNodeMaps = new HashMap<>();
                    for (AiFlowNodeData entryNode : entryNodes) {
                        allNodeMaps.put(entryNode.getNodeId(), entryNode);
                    }

                    // Update the node output at the end of the run and get the next nodes
                    List<AiFlowNodeData> nextNodes = flatResults.stream()
                            .map(item -> onNodeOutput(allNodeMaps.get((String)item.get("nodeId")), item, edges, nodes,processParamMap))
                            .flatMap(Collection::stream)
                            .distinct()
                            .collect(Collectors.toList());
                    log.info("ChatbotFlowOrchestrationExecutionServiceImpl.nextNodes==>{}",JsonUtil.toJSONString(nextNodes));

                    return checkNodeCanRun(nextNodes, edges, nodes,processParamMap);
                });

    }



    /**
     * 结果
     * @param node
     * @param flowNodeRunResult
     * @return
     */
    private  List<AiFlowNodeData>   onNodeOutput(AiFlowNodeData node,Map<String,Object> flowNodeRunResult,List<AiFlowEdgeData> edges,List<AiFlowNodeData> nodes,Map<String,Object> processParamMap){

        log.info("ChatbotFlowOrchestrationExecutionServiceImpl.onNodeOutput node={}",JsonUtil.toJSONString(node));
        String status = (String) flowNodeRunResult.get("executeStatus");
        boolean  isFinish = (boolean) flowNodeRunResult.getOrDefault("isFinish",false);

        StreamEventSourceListener listener = (StreamEventSourceListener) processParamMap.get("chatbotSseListener");
        // 如果节点执行失败，则直接返回失。结束流程
        if (isFinish){
            log.info("ChatbotFlowOrchestrationExecutionServiceImpl.onNodeOutput  isFinish nodeId={},nodeDesc={},node={}",node.getNodeId(),node.getDesc(),node.getNode());
            if (Objects.equals("error",status)){
                listener.onLLmTextEvent("",true);
            }
            listener.onEndEvent();
            return new ArrayList<>();
        }

        // 2. 动态计算需要跳过的目标节点（基于条件分支）
        List<String> skippedTargets = calculateSkippedTargets(node, flowNodeRunResult, edges);
        log.info("ChatbotFlowOrchestrationExecutionServiceImpl.onNodeOutput skippedTargets={}",JsonUtil.toJSONString(skippedTargets));

        // 3. 获取所有下游边，并标记跳过状态
        List<AiFlowEdgeData> targetEdges = edges.stream()
                .filter(edge -> edge.getSource().equals(node.getNodeId()))
                .peek(edge -> edge.setStatus(
                        skippedTargets.contains(edge.getTarget()) ? "skipped" : "active"
                ))
                .collect(Collectors.toList());

        // 4. 返回未被跳过的下游节点（关键修复点）
        return nodes.stream()
                .filter(n -> targetEdges.stream()
                        .anyMatch(edge ->
                                edge.getTarget().equals(n.getNodeId()) &&
                                        !skippedTargets.contains(edge.getTarget())  // 确保跳过节点不进入下游
                        )
                )
                .collect(Collectors.toList());
    }


    private  CompletableFuture<Map<String,Object>> processNodeAsync(AiFlowNodeData node, List<AiFlowEdgeData> runtimeEdges,Map<String,Object> processParamMap ) {
        String traceId =TraceUtils.getTraceId();
        return CompletableFuture.supplyAsync(() -> {
            log.info("ChatbotFlowOrchestrationExecutionServiceImpl.processNodeAsync.traceId: {}", MDC.get("PFTID"));
            if (StringUtil.isBlank(MDC.get("PFTID"))) {
                MDC.put("PFTID", traceId);
            }
            // 取出幂等集合
            Set<String> executedNodeIds = (Set<String>) processParamMap.get("executedNodeIds");
            log.info("ChatbotFlowOrchestrationExecutionServiceImpl.processNodeAsync executedNodeIds={}",JsonUtil.toJSONString(executedNodeIds));

            String status = ChatbotFlowBasicConvertUtils.checkNodeRunStatus(node, runtimeEdges);
            log.info("ChatbotFlowOrchestrationExecutionServiceImpl.processNodeAsync==>nodeId={},node={},nodeType={},status={}",node.getNodeId(),node.getNode(),node.getType(),status);
            if (status.equals("run")) {
                return nodeRunWithActive(node,runtimeEdges,processParamMap);
            } else if (status.equals("skip")) {
                return nodeRunWithSkip(node,runtimeEdges);
            } else {
                return null;
            }
        },aiStreamChatBusinessTTLThreadPoolTaskExecutor);
    }

    /**
     * 计算需要跳过的目标节点
     * @param node
     * @param flowNodeRunResult
     * @param edges
     * @return
     */
    private List<String> calculateSkippedTargets(AiFlowNodeData node,
                                                 Map<String, Object> flowNodeRunResult, List<AiFlowEdgeData> edges) {
        return edges.stream()
                .filter(edge ->
                        edge.getSource().equals(node.getNodeId()) &&
                                edge.getCondition() != null
                )
                .filter(edge -> {
                    AiFlowEdgeCondition cond = edge.getCondition();
                    String actualValue = (String) flowNodeRunResult.get(cond.getVariableKey());
                    return !Objects.equals(actualValue, cond.getVariableValue());
                })
                .map(AiFlowEdgeData::getTarget)
                .collect(Collectors.toList());
    }



    private    Map<String,Object> nodeRunWithActive(AiFlowNodeData node,List<AiFlowEdgeData> edges,Map<String,Object> processParamMap) {
        // 节点执行开始时间
        long startTime = System.currentTimeMillis();
        // 执行脚本
        Map<String,Object> runResult = new HashMap<>();
        if (Objects.nonNull(node.getNodeId())){
            processParamMap.put("currentNodeId",node.getNodeId());
        }
        if (Objects.nonNull(node.getNodeTag())){
            processParamMap.put("currentNodeTag",node.getNodeTag());
        }
        StreamEventSourceListener  listener = (StreamEventSourceListener) processParamMap.get(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) processParamMap.get(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        if (listener.haveEnd()){
            log.info("ChatbotFlowOrchestrationExecutionServiceImpl.nodeRunWithActive 流程已经end");
            runResult.put("isFinish",true);
        }else {
            String  executeVega = node.getNode();
            try {
                Object executeScript = vegaService.executeScript(executeVega, processParamMap);
                if (Objects.isNull(executeScript)){
                    runResult.put("isFinish",true);
                    runResult.put("executeStatus","error");
                }else {
                    runResult = (Map<String, Object>) executeScript;
                    boolean success = (boolean) runResult.getOrDefault("success",true);
                    runResult.put("executeStatus",success?"success":"error");
                }
            }catch (Throwable ex){
                log.error("ChatbotFlowOrchestrationExecutionServiceImpl.nodeRunWithActive 执行脚本异常 ex",ex);
                runResult.put("isFinish",true);
                runResult.put("executeStatus","error");
                ChatBotMonitorContextHolder.setMonitorInfo(node.getNodeId(),"nodeExecuteErrorMsg",ex.getMessage());
            }finally {
                log.info("ChatbotFlowOrchestrationExecutionServiceImpl.nodeRunWithActive nodeId={} 执行完成",node.getNodeId());
                setFlowNodeRunMonitor(node,startTime,System.currentTimeMillis(),listener,runResult,processContext);
            }
        }
        runResult.put("nodeId",node.getNodeId());
        runResult.put("nodeDesc",node.getDesc());
        log.info("ChatbotFlowOrchestrationExecutionServiceImpl.nodeRunWithActive==>runResult={}", JsonUtil.toJSONString(runResult));

        ChatbotFlowBasicConvertUtils.nodeRunFinish(node,edges);

        return runResult;
    }


    private    Map<String,Object> nodeRunWithSkip(AiFlowNodeData node,List<AiFlowEdgeData> edges) {
        log.info("ChatbotFlowOrchestrationExecutionServiceImpl.nodeRunWithActive==>nodeRunWithSkip nodeId={},node={},nodeType={}", node.getNodeId(),node.getNode(),node.getType());

        ChatbotFlowBasicConvertUtils.nodeRunFinish(node,edges);

        Map<String,Object> runResult =new HashMap<>();
        runResult.put("type",node.getType());
        runResult.put("nodeId",node.getNodeId());
        runResult.put("status","success");
        runResult.put("handler",false);
        return runResult;
    }



    private  void   setFlowNodeRunMonitor(AiFlowNodeData node,Long startTime,Long endTime,StreamEventSourceListener listener,Map<String,Object> runResult,ChatbotFlowProcessContext processContext){
        try {
            Map<String, Object> nodeMonitorInfo = ChatBotMonitorContextHolder.getNodeMonitorInfo(node.getNodeId());

            Map<String, Object> monitorInfoMap = new HashMap<>(nodeMonitorInfo);
            monitorInfoMap.put("startTime",startTime);
            monitorInfoMap.put("endTime",endTime);
            monitorInfoMap.put("nodeExecuteStatus",runResult.getOrDefault("executeStatus","success"));
            monitorInfoMap.put("nodeRunResult",runResult);
            Map<String, Map<String, Object>> processContextData = processContext.getData();
            monitorInfoMap.put("nodeFlowContextInfo",processContextData);
            String  userPin = listener.getScreenItemInfo().getPin();
            String  screenItemId = String.valueOf(listener.getScreenItemInfo().getScreenItemId());
            String  screenRecordId = String.valueOf(listener.getScreenItemInfo().getScreenRecordId());
            monitorInfoMap.put("totalTime",endTime-startTime);
            monitorInfoMap.put("isFinish",runResult.getOrDefault("isFinish",false));
            monitorInfoMap.put("nodeId",node.getNodeId());
            monitorInfoMap.put("node",node.getNode());
            monitorInfoMap.put("nodeTag",node.getNodeTag());
            monitorInfoMap.put("nodeDesc",node.getDesc());
            monitorInfoMap.put("streamChatId",listener.getStreamChatId());
            monitorInfoMap.put("traceId",TraceUtils.getTraceId());
            monitorInfoMap.put("monitorType","flow_node_exe");
            Map contextCompResult = processContext.getCompResult(RobotConstants.INTENT_IDENTITY_RESULT_KEY, Map.class);
            monitorInfoMap.put("intentResult",contextCompResult);

            log.info("ChatbotFlowOrchestrationExecutionServiceImpl.nodeRunWithActive nodeMonitorInfo={}",JsonUtil.toJSONString(monitorInfoMap));
            monitor.infoBusiness(BusiTagMonitor.builder().businessTime(System.currentTimeMillis())
                    .classMethods("process-execution-engine-"+node.getNodeId())
                    .businessData(monitorInfoMap)
                    .orderId(String.valueOf(screenRecordId))
                    .diagId(String.valueOf(screenItemId))
                    .traceId(TraceUtils.getTraceId())
                    .userPin(userPin)
                    .extendExt(System.currentTimeMillis())
                    .businessQuota("流程引擎-节点执行").level("1").build());
        }catch (Throwable ex){
            log.error("ChatbotFlowOrchestrationExecutionServiceImpl.nodeRunWithActive setFlowNodeRunMonitor ex",ex);
        }finally {
            log.info("ChatbotFlowOrchestrationExecutionServiceImpl.nodeRunWithActive setFlowNodeRunMonitor 节点日志上报完成");
        }
    }

}
