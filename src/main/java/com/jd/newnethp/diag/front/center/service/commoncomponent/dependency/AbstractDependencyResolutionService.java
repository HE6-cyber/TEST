package com.jd.newnethp.diag.front.center.service.commoncomponent.dependency;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.ump.log4j.MDC;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 抽象依赖解析服务
 * @author songyuntong1
 * @date 2023-02-08 10:48
 */
public abstract class AbstractDependencyResolutionService{

    /**
     * logger
     */
    private final Logger logger = LogUtil.getLogger(getClass());


    /**
     *
     * @param referenceMap key node value 依赖node
     * @return
     */
    protected BusinessModuleDependencyInfo topologicalSort(Map<String, Set<String>> referenceMap){
        //前置校验
        preCheckReferenceMap(referenceMap);

        List<Set<String>> result = new ArrayList<>();
        ArrayList<String> allHandled = new ArrayList<>();
        // 所有节点
        Set<String> allNodeIds = getAllNodeIds(referenceMap);
        // key node value 被依赖node
        Map<String, Set<String>> reverseReferenceMap = buildReverseReferenceMap(referenceMap, allNodeIds);
        // key node value 层级
        Map<String, Integer> nodeInDegreeMap = buildInitialNodeInDegreeMap(referenceMap, allNodeIds);
        //初始化入度为0的数据
        Queue<String> nodeQueue = new LinkedList<>();
        for (String nodeId : allNodeIds) {
            if (nodeInDegreeMap.get(nodeId) == 0) {
                nodeQueue.offer(nodeId);
            }
        }
        //如果是业务初期，配置中可能没有任何依赖，没有依赖也可能是正常业务(这个放到前置进行校验)，为了保证正常的初始校验，选择保留这个，
        if (CollectionUtil.isEmpty(nodeQueue)){
            throw new IllegalArgumentException("no root node,cannot build dependency,please check!");
        }

        //开始计算
        int count = 0;
        while (!nodeQueue.isEmpty()) {
            Set<String> set = new HashSet<>();
            while (!nodeQueue.isEmpty()){
                String node = nodeQueue.poll();
                count++;
                set.add(node);
            }
            result.add(set);
            allHandled.addAll(set);
            for (String node : set) {
                //如果没有人依赖node则跳过
                if (CollectionUtil.isEmpty(reverseReferenceMap.get(node))){
                    continue;
                }
                for (String c : reverseReferenceMap.get(node)) {
                    int inDegree = nodeInDegreeMap.get(c) - 1;
                    nodeInDegreeMap.replace(c, inDegree);
                    if (inDegree == 0) {
                        nodeQueue.add(c);
                    }
                }
            }
        }

        if (count < CollectionUtil.size(allNodeIds)) {
            String restNodes = nodeInDegreeMap.keySet().stream().filter(k -> !allHandled.contains(k))
                    .collect(Collectors.joining(","));
            logger.error("AbstractDependencyResolutionService.topologicalSort->存在循环依赖!循环依赖的node:{}",JsonUtil.toJSONString(restNodes));
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_DEPENDENCY_RESOLVE_INIT_ERROR, String.format("%s,ip:%s,loggerId:%s,循环依赖的node:%s","存在循环依赖", IpUtil.getInet4AddressNoException(), MDC.get(SystemConstant.RX_LOGID),JsonUtil.toJSONString(restNodes)));

            throw new IllegalArgumentException("配置node中存在循环依赖:" + restNodes);
        }



        BusinessModuleDependencyInfo build = BusinessModuleDependencyInfo.builder()
                .referenceMap(referenceMap)
                .reverseReferenceMap(reverseReferenceMap)
                .wholeDependencyMap(buildWholeDependencyMap(referenceMap))
                .allDefinedNodes(allNodeIds)
                .nodeSortedGraph(result)
                .nodeExecuteOrderMap(buildNodesExecuteOrder(result))
                .build();

        return build;
    }

    /**
     * 前置校验node
     * @param referenceMap
     */
    private void preCheckReferenceMap(Map<String, Set<String>> referenceMap){
        if (MapUtils.isEmpty(referenceMap)){
            throw new IllegalArgumentException("依赖关系不能为空");
        }
        Set<String> failedValidSet = new HashSet<>();
        for (Map.Entry<String, Set<String>> entry : referenceMap.entrySet()) {
            String key = entry.getKey();
            Set<String> value = entry.getValue();
            if (CollectionUtil.isNotEmpty(value) && value.contains(key)){
                failedValidSet.add(key);
            }
        }


        if (CollectionUtil.isNotEmpty(failedValidSet)){
            logger.error("AbstractDependencyResolutionService.preCheckNodes->依赖node不合法,不能自己依赖自己,failedValidSet:{}",JsonUtil.toJSONString(failedValidSet));
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_DEPENDENCY_RESOLVE_INIT_ERROR, String.format("%s,ip:%s,loggerId:%s,failedValidSet:%s","依赖node不合法,不能自己依赖自己", IpUtil.getInet4AddressNoException(), MDC.get(SystemConstant.RX_LOGID),JsonUtil.toJSONString(failedValidSet)));
            throw new IllegalArgumentException("依赖node不合法,不能自己依赖自己");
        }

    }

    /**
     * 校验依赖Node
     * @param node 依赖Node
     * @return false:校验不通过
     */
    protected Boolean checkBeanNode(DependencyNode node){
        //校验自我依赖,校验node是否合法(bean是否存在，functionId是否合法等)
        return Boolean.TRUE;
    }





    /**
     * 初始化配置时使用(校验不存在循环依赖后使用)
     * @param referenceMap
     * @return
     */
    private Map<String,Set<String>> buildWholeDependencyMap(Map<String, Set<String>> referenceMap){
        if (MapUtils.isEmpty(referenceMap)) return null;
        Map<String,Set<String>> allDependNodesMap = new HashMap<>();
        for (String key : referenceMap.keySet()){
            HashSet<String> keyDependents = new HashSet<>();

            Queue<String> queue = new LinkedList<>();
            Set<String> set = referenceMap.get(key);
            if (CollectionUtil.isNotEmpty(set)){
                for (String node : set){
                    queue.offer(node);
                }
            }
            while (!queue.isEmpty()){
                String node = queue.poll();
                keyDependents.add(node);
                Set<String> dbs = referenceMap.get(node);
                if (CollectionUtil.isNotEmpty(dbs)){
                    dbs.stream().filter(Objects::nonNull).forEach(queue::offer);
                }
            }
            allDependNodesMap.put(key,keyDependents);
        }
        return allDependNodesMap;
    }

    /**
     * 构建初始入度map
     * @param referenceMap
     * @return
     */
    private Map<String, Integer> buildInitialNodeInDegreeMap(Map<String, Set<String>> referenceMap, Set<String> allNodeIds){
        HashMap<String, Integer> initialNodeInDegreeMap = new HashMap<>();
        for (String key : allNodeIds){
            if (CollectionUtil.isEmpty(referenceMap.get(key))){
                initialNodeInDegreeMap.put(key,0);
                continue;
            }
            Set<String> dependencySet = referenceMap.get(key);
            initialNodeInDegreeMap.put(key,CollectionUtil.size(dependencySet));
        }
        return initialNodeInDegreeMap;
    }

    /**
     * 我依赖了谁-->谁依赖了我
     * @param referenceMap
     * @return
     */
    private Map<String,Set<String>> buildReverseReferenceMap(Map<String, Set<String>> referenceMap, Set<String> allNodeIds){
        if (MapUtils.isEmpty(referenceMap)){
            return null;
        }
        HashMap<String, Set<String>> reverseReferenceMap = new HashMap<>();
        //初始化
        for (String nodeId : allNodeIds){
            HashSet<String> set = new HashSet<>();
            reverseReferenceMap.put(nodeId,set);
        }
        //开始统计
        for (String key : referenceMap.keySet()){
            Set<String> set = referenceMap.get(key);
            if (CollectionUtil.isNotEmpty(set)){
                for (String db : set){
                    reverseReferenceMap.get(db).add(key);
                }
            }

        }
        return reverseReferenceMap;
    }


    /**
     * 获取所有配置的node
     * @param referenceMap
     * @return
     */
    private Set<String> getAllNodeIds(Map<String, Set<String>> referenceMap){
        if (MapUtils.isEmpty(referenceMap)){
            return new HashSet<>();
        }
        HashSet<String> nodeIds = new HashSet<>();
        for (Map.Entry<String, Set<String>> entry : referenceMap.entrySet()) {
            String key = entry.getKey();
            Set<String> value = entry.getValue();
            nodeIds.add(key);
            if (CollectionUtil.isNotEmpty(value)){
                nodeIds.addAll(value);
            }
        }
        return nodeIds;
    }

    /**
     * node执行顺序,order越小执行顺序越高
     * @param nodeSortedGraph
     * @return
     */
    private Map<String,Integer> buildNodesExecuteOrder(List<Set<String>> nodeSortedGraph){
        if (CollectionUtil.isEmpty(nodeSortedGraph)) return null;
        HashMap<String, Integer> nodesExecuteOrder = new HashMap<>();
        Integer order = 0;
        for (Set<String> set : nodeSortedGraph){
            for (String node : set){
                nodesExecuteOrder.put(node,order);
            }
            order ++;
        }
        return nodesExecuteOrder;
    }




    @Builder
    @Getter
    static class BusinessModuleDependencyInfo{
        //key为A,value为A所依赖的集合
        private final Map<String, Set<String>> referenceMap;
        //key为A,value为依赖A的集合
        private final Map<String, Set<String>> reverseReferenceMap;
        //key为nodeId,value集合为其真正依赖的所有nodeId
        private final Map<String,Set<String>> wholeDependencyMap;
        //用于存放所有定义了依赖的nodeId
        private final Set<String> allDefinedNodes;
        //结果--->排好序、分好组的graph,用于指导node执行顺序
        private final List<Set<String>> nodeSortedGraph;
        //node执行优先级,order越小优先级越高
        private final Map<String,Integer> nodeExecuteOrderMap;
    }


}
