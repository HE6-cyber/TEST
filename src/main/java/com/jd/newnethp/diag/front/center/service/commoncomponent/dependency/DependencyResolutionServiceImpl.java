package com.jd.newnethp.diag.front.center.service.commoncomponent.dependency;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.Getter;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;

/**
 * base initBean依赖解析
 * 可复用预问诊、pageSupport、消息initBean执行
 * @author songyuntong1
 * @date 2023-01-05 15:13
 */
@Service(DependencyResolutionServiceImpl.RESOLUTION_ID)
public class DependencyResolutionServiceImpl extends AbstractDependencyResolutionService implements DependencyResolutionService,DependencyReloadService,DependencyNode {

    public static final String RESOLUTION_ID = "dependencyResolutionService";
    /**
     * logger
     */
    private final Logger logger = LogUtil.getLogger(getClass());
    /**
     * 构建依赖相关信息
     */
    @Getter
    private Map<String,BusinessModuleDependencyInfo> infoMap = new ConcurrentHashMap<>();
    /**
     * beanNodeMap
     * key:businessModule
     * value:Map<nodeId,BeanNode>
     */
    @Getter
    private Map<String,Map<String, BeanDependencyNode>> nodeInfoMap = new ConcurrentHashMap<>();

    /**
     * 读写锁
     */
    private static final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();



    @Override
    public List<Set<BeanDependencyNode>> generateDependencyGraph(List<BeanDependencyNode> nodes, BusinessModuleEnum businessModuleEnum) {
        logger.info("DependencyResolutionServiceImpl.generateDependencyGraph->nodes:{},businessModule:{}",JsonUtil.toJSONString(nodes),JsonUtil.toJSONString(businessModuleEnum));
        List<Set<BeanDependencyNode>> res = this.queryBusinessTopologicalSortWrapper(nodes, businessModuleEnum, ExcludeParamEnum.NO_EXCLUDE);
        logger.info("DependencyResolutionServiceImpl.generateDependencyGraph->node 执行顺序res:{}",JsonUtil.toJSONString(res));
        return res;
    }

    @Deprecated
    @Override
    public List<Set<BeanDependencyNode>> generateDependencyGraphSafeExcludeParam(List<BeanDependencyNode> nodes, BusinessModuleEnum businessModuleEnum) {
        logger.info("DependencyResolutionServiceImpl.generateDependencyGraphSafeExcludeParam->nodes:{},businessModule:{}",JsonUtil.toJSONString(nodes),JsonUtil.toJSONString(businessModuleEnum));
        List<Set<BeanDependencyNode>> res = this.queryBusinessTopologicalSortWrapper(nodes, businessModuleEnum, ExcludeParamEnum.SAFE_EXCLUDE);
        logger.info("DependencyResolutionServiceImpl.generateDependencyGraphSafeExcludeParam->node 执行顺序res:{}",JsonUtil.toJSONString(res));
        return res;
    }

    @Deprecated
    @Override
    public List<Set<BeanDependencyNode>> generateDependencyGraphAllExcludeParam(List<BeanDependencyNode> nodes, BusinessModuleEnum businessModuleEnum) {
        logger.info("DependencyResolutionServiceImpl.generateDependencyGraphAllExcludeParam->nodes:{},businessModule:{}",JsonUtil.toJSONString(nodes),JsonUtil.toJSONString(businessModuleEnum));
        List<Set<BeanDependencyNode>> res = this.queryBusinessTopologicalSortWrapper(nodes, businessModuleEnum, ExcludeParamEnum.ALL_EXCLUDE);
        logger.info("DependencyResolutionServiceImpl.generateDependencyGraphAllExcludeParam->node 执行顺序res:{}",JsonUtil.toJSONString(res));
        return res;
    }

    /**
     * 对外提供拓扑排序的能力,纯内存计算
     * A依赖B、B依赖C、D
     * A-->[B]
     * B-->[C,D]
     * @param referenceMap
     * @return
     */
    @Override
    public List<Set<String>> businessTopologicalSort(Map<String, Set<String>> referenceMap){
        logger.info("DependencyResolutionServiceImpl.businessTopologicalSort->对外生成拓扑排序referenceMap:{}",JsonUtil.toJSONString(referenceMap));
        List<Set<String>> beanSortedGraph = null;
        if (MapUtils.isNotEmpty(referenceMap)){
            //调用父类方法-拓扑排序进行计算
            BusinessModuleDependencyInfo businessModuleDependencyInfo = topologicalSort(referenceMap);
            if (Objects.nonNull(businessModuleDependencyInfo)){
                beanSortedGraph = businessModuleDependencyInfo.getNodeSortedGraph();
            }
        }


        logger.info("DependencyResolutionServiceImpl.businessTopologicalSort->beanSortedGraph:{}",JsonUtil.toJSONString(beanSortedGraph));
        return beanSortedGraph;

    }

    @Override
    public List<Set<BeanDependencyNode>> businessTopologicalSort(List<BeanDependencyNode> nodes) {
        logger.info("DependencyResolutionServiceImpl.businessTopologicalSort--->对外生成拓扑排序nodes:{}",JsonUtil.toJSONString(nodes));
        if (CollectionUtil.isEmpty(nodes)){
            return null;
        }
        List<Set<BeanDependencyNode>> topologicalSort = generateBusinessTopologicalSort(nodes, null, false);
        logger.info("DependencyResolutionServiceImpl.businessTopologicalSort--->topologicalSort:{}",JsonUtil.toJSONString(topologicalSort));
        return topologicalSort;
    }

    @Override
    public void reload(String configStr,BusinessModuleEnum businessModuleEnum){
        logger.info("DependencyResolutionService.reload->configStr:{},businessModuleEnum:{}",configStr,JsonUtil.toJSONString(businessModuleEnum));
        //解析
        if (StringUtil.isBlank(configStr) || Objects.isNull(businessModuleEnum)){
            logger.error("DependencyResolutionService.reload-->依赖配置及businessModuleEnum不可为空");
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_DEPENDENCY_RESOLVE_INIT_ERROR, "依赖配置及businessModuleEnum不可为空");
            throw new IllegalArgumentException("init依赖配置及businessModuleEnum不可为空");
        }
        //解析构建
        List<Set<BeanDependencyNode>> sortedGraph = null;
        try {
            List<BeanDependencyNode> beanDependencyNodes = JsonUtil.parseArray(configStr, BeanDependencyNode.class);
            if (CollectionUtil.isEmpty(beanDependencyNodes)){
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_DEPENDENCY_RESOLVE_INIT_ERROR, "依赖配置不可为空");
                throw new IllegalArgumentException("init依赖配置不可为空");
            }
            //构建
            sortedGraph = generateBusinessTopologicalSort(beanDependencyNodes, businessModuleEnum, true);
        } catch (Exception e) {
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_DEPENDENCY_RESOLVE_INIT_ERROR, businessModuleEnum.getBusinessModuleDesc()+"->依赖配置加载出错,请检查");
            logger.error("DependencyResolutionService.reload",e);
            throw e;
        }
        //改变属性
        logger.info("DependencyResolutionService.reload-->依赖图构建完成,sortedGraph:{}",JsonUtil.toJSONString(sortedGraph));
    }


    /**
     * (基于本地缓存的查询)包装queryBusinessTopologicalSort 桥接出入参
     * @see DependencyResolutionServiceImpl#queryBusinessTopologicalSort,
     * 查询的时候只关心生成BeanDependencyNode的nodeId逻辑
     * @see BeanDependencyNode
     * @param nodes
     * @param businessModuleEnum
     * @param excludeParam
     * @return
     */
    private List<Set<BeanDependencyNode>> queryBusinessTopologicalSortWrapper(List<BeanDependencyNode> nodes, BusinessModuleEnum businessModuleEnum, ExcludeParamEnum excludeParam) {
        if (CollectionUtil.isEmpty(nodes) || Objects.isNull(businessModuleEnum) || Objects.isNull(excludeParam)){
            throw new IllegalArgumentException("nodes,BusinessModule,excludeParam不可为空");
        }

        //先根据业务线把数据从全局变量中先统一拿出来，后续去直接使用，避免多次去从本地缓存中拿，因为本地缓存会因为配置的更新而更新，从而并发异常导致前后两次拿到的不一样

        Map<String, BeanDependencyNode> nodeIdMap = Maps.newHashMap();
//        nodes.stream().collect(Collectors.toMap(this::getNodeId, o -> o));
        for(BeanDependencyNode node : nodes){
            nodeIdMap.put(getNodeId(node),node);
        }

        //先去重,校验删除空字符串
        //1、入参处理
        Set<String> needHandledNodeIds = nodeIdMap.keySet().stream().filter(StringUtil::isNoneBlank).collect(Collectors.toSet());


        //2、准备数据---> 加读锁，此处加读锁
        Map<String, BeanDependencyNode> originalNodeIdMap;
        BusinessModuleDependencyInfo dependencyInfo;
        try {
            lock.readLock().lock();
            originalNodeIdMap = nodeInfoMap.get(businessModuleEnum.getBusinessModule());
            dependencyInfo = infoMap.get(businessModuleEnum.getBusinessModule());
        } finally {
            lock.readLock().unlock();
        }
        //如果没有数据，则进行报警处理
        if (Objects.isNull(dependencyInfo)){
            String moduleDesc = businessModuleEnum.getBusinessModuleDesc();
            String msg = "业务线[" + moduleDesc + "]未进行依赖注册,请检查配置";
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_DEPENDENCY_RESOLVE_INIT_ERROR, msg);
            throw new IllegalArgumentException(msg);
        }


        List<Set<String>> sortedNodes = this.queryBusinessTopologicalSort(needHandledNodeIds, dependencyInfo, excludeParam);

        //下面这行不能和上面的调用queryBusinessTopologicalSort这一行的方法更换顺序，因为补充nodeIdMap是后续的操作
        //考虑到查询的node可能没有在配置中注册，所以将该次查询临时生成的nodeIdMap再加上originalMap
        nodeIdMap.putAll(originalNodeIdMap);

        ArrayList<Set<BeanDependencyNode>> res = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(sortedNodes)){
            for (Set<String> set : sortedNodes){
                if (CollectionUtil.isNotEmpty(set)){

                    Set<BeanDependencyNode> beanDependencyNodes = set.stream().map(nodeIdMap::get).collect(Collectors.toSet());
                    res.add(beanDependencyNodes);
                }
            }
        }

        return res;
    }


    /**
     * 生成执行排序(查询)---根据加载时拓扑排序的数据缓存来构建业务运行时执行顺序--->桥接父类方法,所有的依赖项均为string
     * @param needHandledNodeIds 需要处理依赖的nodeId
     * @param dependencyInfo 业务线对应的dependencyInfo(需要传进来)
     * @param excludeParam 需要排除入参选项(比如A依赖B,B依赖C,D),
     *                     入参      NO_EXCLUDE             SAFE_EXCLUDE           ALL_EXCLUDE
     *                     [A]      [[C,D],[B],[A]]         [[C,D],[B]]           [[C,D],[B]]
     *                     [A,B]    [[C,D],[B],[A]]         [[C,D],[B]]             [[C,D]]
     * @return
     */
    private List<Set<String>> queryBusinessTopologicalSort(Set<String> needHandledNodeIds, BusinessModuleDependencyInfo dependencyInfo, ExcludeParamEnum excludeParam) {
        if (CollectionUtil.isEmpty(needHandledNodeIds) || Objects.isNull(dependencyInfo)){
            throw new IllegalArgumentException("needHandledNodeIds或dependencyInfo不可为空");
        }
        Set<String> allBeans = this.supplyBeans(needHandledNodeIds,dependencyInfo,excludeParam);
        if (CollectionUtil.isEmpty(allBeans)){
            //supplyBeans之后可能为空,因为可以完全把入参排除掉
            return null;
        }
        Map<String, Integer> beanExecuteOrderMap = dependencyInfo.getNodeExecuteOrderMap();

        Map<Integer, Set<String>> treeMap = new TreeMap<>();
        //没有在依赖配置中配置的nodeId(说明没有任何相关依赖)统一放到第一梯队执行
        Set<String> unConfiguredNodeIds = new HashSet<>();
        for (String bean : allBeans){
            Integer order = beanExecuteOrderMap.get(bean);
            if (Objects.isNull(order)){
                unConfiguredNodeIds.add(bean);
                continue;
            }
            Set<String> beans = treeMap.get(order);
            if (CollectionUtil.isEmpty(beans)){
                Set<String> set = new HashSet<>();
                set.add(bean);
                treeMap.put(order,set);
            } else {
                beans.add(bean);
            }
        }
        //获取bean执行的顺序,分组放入返回
        List<Set<String>> res = new ArrayList<>(treeMap.values());

        if (CollectionUtil.isNotEmpty(unConfiguredNodeIds)){
            if (CollectionUtil.isEmpty(res)){
                //如果入参的bean在配置中均没有体现，即treeMap.values()为空，所有的bean均在unConfiguredNodeIds中，此处专门处理下
                res.add(unConfiguredNodeIds);
            } else {
                Set<String> firstOrder = res.get(0);
                firstOrder.addAll(unConfiguredNodeIds);
            }
        }
        return res;
    }

    /**
     * 根据入参bean补充潜在依赖的bean
     * @param beans
     * @return
     */
    private Set<String> supplyBeans(Set<String> beans, BusinessModuleDependencyInfo dependencyInfo, ExcludeParamEnum excludeParam){
        //1、校验
        if (CollectionUtil.isEmpty(beans) || Objects.isNull(excludeParam)){
            return beans;
        }

        Map<String, Set<String>> wholeDependencyMap = dependencyInfo.getWholeDependencyMap();

        //bean如果没有任何相关依赖,此处不再校验,后期处理时直接放到第一梯队执行,但是建议都配在里面方便管理
//        Set<String> allDefinedBeans = dependencyInfo.getAllDefinedNodes();
//        Set<String> err = new HashSet<>();
//        for (String bean : beans){
//            if (!allDefinedBeans.contains(bean)){
//                err.add(bean);
//            }
//        }
//        if (CollectionUtil.isNotEmpty(err)){
//            String msg = String.format("使用的bean:%s,未在配置中定义,建议配置",JsonUtil.toJSONString(err));
//            logger.info("DependencyResolutionService.buildMapReferenceMap-->bean未定义,msg:{}",msg);
////            throw new IllegalArgumentException(msg);
//        }

        //2、补充bean
        Set<String> allBeans = new HashSet<>();
        for (String bean : beans){
            Set<String> bs = wholeDependencyMap.get(bean);
            if (CollectionUtil.isNotEmpty(bs)){
                //如果入参的中的bean之间有依赖，此时也会放进去入参,这是为了保证执行时安全,所有的依赖项均需要先执行
                allBeans.addAll(bs);
            }
        }
        //如果不排除入参,添加所有入参。如果是安全排除或者全部排除，先不添加入参，后续如果有依赖会再次添加进去
        if (excludeParam == ExcludeParamEnum.NO_EXCLUDE) {
            allBeans.addAll(beans);
        }

        //如果是全部排除,在补充完成后再次进行排除
        if (excludeParam == ExcludeParamEnum.ALL_EXCLUDE){
            allBeans.removeAll(beans);
        }
        return allBeans;
    }


    /**
     * 核心加载方法--->通过拓扑排序生成
     * @param beanDependencyNodes beanDependencyNodes
     * @param isInit:非配置加载选择false
     * @return
     */
    private List<Set<BeanDependencyNode>> generateBusinessTopologicalSort(List<BeanDependencyNode> beanDependencyNodes, BusinessModuleEnum businessModuleEnum, Boolean isInit) {

        if (CollectionUtil.isEmpty(beanDependencyNodes)){
            throw new IllegalArgumentException("beanDependencyNodes不可为空");
        }

        // key node value 依赖node
        Map<String, Set<String>> referenceMap = buildReferenceMap(beanDependencyNodes);
        //调用父类方法-拓扑排序进行计算
        BusinessModuleDependencyInfo businessModuleDependencyInfo = topologicalSort(referenceMap);

        Map<String, BeanDependencyNode> dependencyNodeMap = buildBusinessNodeMap(beanDependencyNodes);


        List<Set<BeanDependencyNode>> res = new ArrayList<>();
        if (Objects.isNull(businessModuleDependencyInfo) || CollectionUtil.isEmpty(businessModuleDependencyInfo.getNodeSortedGraph())){
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_DEPENDENCY_RESOLVE_INIT_ERROR, "拓扑排序生成结果为空，错误，请确认");
            throw new IllegalArgumentException("拓扑排序生成结果为空，错误，请确认");
        }

        if (isInit){
            //初始化设置属性
            //读写锁，此处加写锁
            try {
                lock.writeLock().lock();
                logger.info("DependencyResolutionServiceImpl.generateBusinessTopologicalSort-->加锁后写入");
                infoMap.put(businessModuleEnum.getBusinessModule(),businessModuleDependencyInfo);
                nodeInfoMap.put(businessModuleEnum.getBusinessModule(),dependencyNodeMap);
            } finally {
                lock.writeLock().unlock();
            }
        }


        List<Set<String>> beanSortedGraph = businessModuleDependencyInfo.getNodeSortedGraph();

        for (Set<String> innerSet : beanSortedGraph){
            //此处innerSet不会为空,父类生成beanSortedGraph的逻辑已经保证了其不为空
            Set<BeanDependencyNode> nodes = innerSet.stream().map(dependencyNodeMap::get).collect(Collectors.toSet());
            res.add(nodes);
        }

        return res;
    }


    /**
     * 构建referenceMap
     * @param nodes
     * @return
     */
    private Map<String, Set<String>> buildReferenceMap(List<BeanDependencyNode> nodes){
        Map<String, Set<String>> referenceMap = new HashMap<>();
        if (CollectionUtil.isEmpty(nodes)){
            return referenceMap;
        }
        for (BeanDependencyNode node : nodes){
            String nodeId = getNodeId(node);
            Set<BeanDependencyNode> dependencyNodeSet = node.getDependencyNodes();
            Set<String> dependencyNodeIdSet = new HashSet<>();
            if (CollectionUtil.isNotEmpty(dependencyNodeSet)){
                dependencyNodeIdSet = dependencyNodeSet.stream().map(this::getNodeId).collect(Collectors.toSet());
            }
            referenceMap.put(nodeId,dependencyNodeIdSet);
        }
        return referenceMap;
    }

    /**
     * 构建nodeMap
     * @param nodes
     * @return
     */
    private Map<String, BeanDependencyNode> buildBusinessNodeMap(List<BeanDependencyNode> nodes){
        Map<String, BeanDependencyNode> nodeMap = new HashMap<>();
        if (CollectionUtil.isEmpty(nodes)){
            return nodeMap;
        }
        //优先put key层级的node数据
        for (BeanDependencyNode node : nodes){
            if (Objects.nonNull(node)){
                String nodeId = getNodeId(node);
                nodeMap.put(nodeId,node);
                //这时候放进去的node是完成的信息，其中的dependencyNodes也有值，如果是在value中定义的，再put进去可能会丢失一些信息，所以根据key来放入
            }
        }

        //有的node并没有在key中被定义,只是作为依赖出现,此时再次put value中的node,这里采用putIfAbsent方法
        for (BeanDependencyNode node : nodes){
            Set<BeanDependencyNode> dependencyNodes = node.getDependencyNodes();
            if (CollectionUtil.isNotEmpty(dependencyNodes)){
                for (BeanDependencyNode valueNode : dependencyNodes){
                    nodeMap.putIfAbsent(getNodeId(valueNode),valueNode);
                }
            }
        }

        return nodeMap;
    }




    /**
     * 生成执行nodeId,可以用来标记业务模块下唯一bean
     * @param node
     * @return
     */
    @Override
    public String getNodeId(BeanDependencyNode node) {
        if (Objects.isNull(node)){
            throw new IllegalArgumentException("node不能为空");
        }
        return String.format("%s%s",node.getNode(), StringUtil.isBlank(node.getFunctionId()) ? "" : "_"+node.getFunctionId());
    }







    @Deprecated
    enum ExcludeParamEnum {
        //不排除入参:生成所有相关依赖的bean执行图
        NO_EXCLUDE,
        //安全排除:如果入参之间有依赖，只排除不被依赖的入参bean
        SAFE_EXCLUDE,
        //排除全部入参:不保证解析后依赖的安全性
        ALL_EXCLUDE,
    }

}
