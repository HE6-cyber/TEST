package com.jd.newnethp.diag.front.center.service.prediagguide.dependency;

import com.google.common.collect.Sets;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.BeanDependencyNode;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.DependencyResolutionServiceImpl;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.BusinessModuleEnum;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.*;

/**
 * @author songyuntong1
 * @date 2023-01-10 14:44
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class DependencyResolutionServiceImplTest {

    @InjectMocks
    private DependencyResolutionServiceImpl service;

    /**
     * 测试排序(纯粹的排序)
     */
    @Test
    public void testSort(){
        HashMap<String, Set<String>> referenceMap = new HashMap<>(); //存放边
        referenceMap.put("A", Sets.newHashSet());
        referenceMap.put("B",Sets.newHashSet());
        referenceMap.put("C", Sets.newHashSet("A"));
        referenceMap.put("D", Sets.newHashSet("M","A"));
        referenceMap.put("M", Sets.newHashSet("B"));
        referenceMap.put("E", Sets.newHashSet("B"));
        referenceMap.put("F", Sets.newHashSet("C","D"));
        referenceMap.put("G", Sets.newHashSet("B","D","E"));


        //测试循环依赖
//        referenceMap.put("C", Sets.newHashSet("A","F"));


        List<Set<String>> sets = service.businessTopologicalSort(referenceMap);

        ArrayList<Set<String>> sets1 = new ArrayList<>();
        sets1.add(Sets.newHashSet("A","B"));
        sets1.add(Sets.newHashSet("C","E","M"));
        sets1.add(Sets.newHashSet("D"));
        sets1.add(Sets.newHashSet("F","G"));

        this.checkTwo2DList(sets1,sets);
        System.out.println(sets);
    }

    /**
     * 测试循环依赖
     */
    @Test
    public void testSortCycle() {
        HashMap<String, Set<String>> referenceMap = new HashMap<>(); //存放边
        referenceMap.put("A", Sets.newHashSet());
        referenceMap.put("B",Sets.newHashSet());
        referenceMap.put("C", Sets.newHashSet("A"));
        referenceMap.put("D", Sets.newHashSet("M","A"));
        referenceMap.put("M", Sets.newHashSet("B"));
        referenceMap.put("E", Sets.newHashSet("B"));
        referenceMap.put("F", Sets.newHashSet("C","D"));
        referenceMap.put("G", Sets.newHashSet("B","D","E"));


        //测试循环依赖
        referenceMap.put("C", Sets.newHashSet("A","F"));
//        referenceMap.put("C", Sets.newHashSet("C"));
        try {
            List<Set<String>> sets = service.businessTopologicalSort(referenceMap);
        } catch (IllegalArgumentException e) {
            if (StringUtil.equals(e.getMessage(),"配置node中存在循环依赖:C,F")){
                System.out.println("测试循环依赖成功");
            }else {
                throw e;
            }
        }

    }


    /**
     * 测试配置加载和计算
     */
    @Test
    public void testGenerateDependencyGraph(){
        String configStr = getConfigStr();
        service.reload(configStr, BusinessModuleEnum.PRE_DIAG);
        List<String> strings = Arrays.asList("E", "B","G");

        System.out.println(JsonUtil.toJSONString(service.getInfoMap()));
        List<BeanDependencyNode> beanDependencyNodes = convertToNode(strings);
        List<Set<BeanDependencyNode>> sets = service.generateDependencyGraph(beanDependencyNodes, BusinessModuleEnum.PRE_DIAG);
        System.out.println(JsonUtil.toJSONString(sets));
        List<Set<String>> sets1 = convertNodeToId(sets);


        ArrayList<Set<String>> sets2 = new ArrayList<>();
        sets2.add(Sets.newHashSet("A","B"));
        sets2.add(Sets.newHashSet("E","M"));
        sets2.add(Sets.newHashSet("D"));
        sets2.add(Sets.newHashSet("G"));


        checkTwo2DList(sets1,sets2);

    }

    @Test
    public void testConfigNotContainsInParams(){
        String configStr = getConfigStr();
        service.reload(configStr, BusinessModuleEnum.PRE_DIAG);
        //入参中有X，未在配置中指定
        List<String> strings = Arrays.asList("E", "B","G","X");
//        strings = Arrays.asList("N","X");

//        System.out.println(JsonUtil.toJSONString(service.getInfoMap()));
        List<BeanDependencyNode> beanDependencyNodes = convertToNode(strings);
        List<Set<BeanDependencyNode>> sets = service.generateDependencyGraph(beanDependencyNodes, BusinessModuleEnum.PRE_DIAG);
//        System.out.println(JsonUtil.toJSONString(sets));
        List<Set<String>> sets1 = convertNodeToId(sets);


        ArrayList<Set<String>> sets2 = new ArrayList<>();
        sets2.add(Sets.newHashSet("A","B","X"));
        sets2.add(Sets.newHashSet("E","M"));
        sets2.add(Sets.newHashSet("D"));
        sets2.add(Sets.newHashSet("G"));


        checkTwo2DList(sets1,sets2);

    }


    @Deprecated
    @Test
    public void testGenerateDependencyGraphSafeExcludeParam(){
//        String configStr = getConfigStrSimple();
        String configStr = getConfigStr();
        service.reload(configStr, BusinessModuleEnum.PRE_DIAG);
        List<String> strings = Arrays.asList("D", "F");
        List<BeanDependencyNode> beanDependencyNodes = convertToNode(strings);
        System.out.println(JsonUtil.toJSONString(service.getInfoMap()));
        List<Set<BeanDependencyNode>> sets = service.generateDependencyGraphSafeExcludeParam(beanDependencyNodes, BusinessModuleEnum.PRE_DIAG);
        System.out.println(JsonUtil.toJSONString(sets));

    }

    @Deprecated
    @Test
    public void testGenerateDependencyGraphAllExcludeParam(){
        String configStr = getConfigStrSimple();
        service.reload(configStr, BusinessModuleEnum.PRE_DIAG);
        List<String> strings = Arrays.asList("A", "B");
        List<BeanDependencyNode> beanDependencyNodes = convertToNode(strings);
        System.out.println(JsonUtil.toJSONString(service.getInfoMap()));
        List<Set<BeanDependencyNode>> sets = service.generateDependencyGraphAllExcludeParam(beanDependencyNodes, BusinessModuleEnum.PRE_DIAG);
        System.out.println(JsonUtil.toJSONString(sets));

    }




    private void checkTwo2DList(List<Set<String>> list1, List<Set<String>> list2){
        //包含两个均为null的情况
        if (list1 == list2){
            return;
        }
        if (CollectionUtil.isEmpty(list1) || CollectionUtil.isEmpty(list2)){
            throw new IllegalArgumentException("入参集合其中有一个为空");
        }
        if (list1.size() != list2.size()){
            throw new IllegalArgumentException("集合大小不一样");
        }
        for (int i = 0; i < list1.size(); i++) {
            Set<String> set1 = list1.get(i);
            Set<String> set2 = list2.get(i);
            //检查两个集合是否相同
            if (set1.size()!=set2.size()){
                throw new IllegalArgumentException("集合不一样,index:"+i);
            }
            set1.addAll(set2);
//            System.out.println(JsonUtil.toJSONString(set1));
            set1.removeAll(set2);
//            System.out.println(JsonUtil.toJSONString(set1));

            if (CollectionUtil.isNotEmpty(set1)){
                throw new IllegalArgumentException("集合不一样,index:"+i);

            }
        }

        System.out.println("检查通过");

    }

    private static List<Set<String>> convertNodeToId(List<Set<BeanDependencyNode>> list){
        List<Set<String>> res = new ArrayList<>();
        for (Set<BeanDependencyNode> set : list){
            HashSet<String> strings = new HashSet<>();
            for (BeanDependencyNode node : set){
                strings.add(node.getNode());
            }
            res.add(strings);
        }
        return res;
    }

    //**********准备数据*********

    public static String getConfigStrSimple(){
        HashMap<String, Set<String>> referenceMap = new HashMap<>(); //存放边

        referenceMap.put("A", Sets.newHashSet("B"));
        referenceMap.put("B", Sets.newHashSet("C","D"));

        List<BeanDependencyNode> beanDependencyNodes = buildNodes(referenceMap);
        System.out.println(JsonUtil.toJSONString(beanDependencyNodes));
        return JsonUtil.toJSONString(beanDependencyNodes);
    }


    /**
     * 获取配置
     * @return
     */
    public static String getConfigStr(){
        HashMap<String, Set<String>> referenceMap = new HashMap<>(); //存放边
//        referenceMap.put("A", Sets.newHashSet());
//        referenceMap.put("B",Sets.newHashSet());
        referenceMap.put("C", Sets.newHashSet("A"));
        referenceMap.put("D", Sets.newHashSet("M","A"));
        referenceMap.put("M", Sets.newHashSet("B"));
        referenceMap.put("E", Sets.newHashSet("B"));
        referenceMap.put("F", Sets.newHashSet("C","D"));
        referenceMap.put("G", Sets.newHashSet("B","D","E"));

        //测试循环依赖
//        referenceMap.put("C",Sets.newHashSet("A","F"));

        List<BeanDependencyNode> beanDependencyNodes = buildNodes(referenceMap);

//        System.out.println(JsonUtil.toJSONString(beanDependencyNodes));

        return JsonUtil.toJSONString(beanDependencyNodes);
    }



    private static List<BeanDependencyNode> buildNodes(Map<String, Set<String>> referenceMap){
        ArrayList<BeanDependencyNode> list = new ArrayList<>();
        for (Map.Entry<String, Set<String>> entry : referenceMap.entrySet()) {
            String key = entry.getKey();
            Set<String> values = entry.getValue();
            Set<BeanDependencyNode> nodes = new HashSet<>();
            for (String str : values){
                BeanDependencyNode node = convertToNode(str);
                nodes.add(node);
            }
            BeanDependencyNode build = BeanDependencyNode.builder().dependencyNodes(nodes).node(key).build();
            list.add(build);

        }
        return list;


    }

    private static BeanDependencyNode convertToNode(String node){
        BeanDependencyNode build = BeanDependencyNode.builder().node(node).build();
        return build;
    }

    private static List<BeanDependencyNode> convertToNode(List<String> nodes){
        ArrayList<BeanDependencyNode> res = new ArrayList<>();
        for (String node : nodes){
            BeanDependencyNode build = BeanDependencyNode.builder().node(node).build();
            res.add(build);
        }
        return res;
    }




}
