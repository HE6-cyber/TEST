package com.jd.newnethp.diag.front.center.service.patient.doctor.impl;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.NumberUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MyDoctorServiceListNewDTO;
import com.jd.newnethp.diag.front.center.service.patient.doctor.MyServiceInitData;
import com.jd.newnethp.diag.front.center.service.patient.doctor.bo.MyServiceParam;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.ump.profiler.CallerInfo;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

/**
 * @Classname MyServiceBaseInitData
 * @Description 我的服务基础类   通用逻辑处理
 * @Date 2023/1/10 9:58 上午
 * @Created by xuheng
 */
public abstract class AbstractMyServiceInitData implements MyServiceInitData {
    protected String key = null;
    /**
     * 日志
     */
    protected Logger logger = LogUtil.getLogger(this.getClass());

    @Resource
    protected ExecutorService myServiceThreadPoolTaskExecutor;

    /**
     * Redis服务
     */
    @Autowired
    protected JimRedisService jimRedisService;
    /**
     * 订单中台接口
     */
    @Autowired
    protected DiagDetailInfoRpc diagDetailInfoRpc;

    public AbstractMyServiceInitData(){
        this.key = getClass().getSimpleName();
    }

    @Override
    public void count(MyServiceParam param) {
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.DEFAULT_ABSTRACTMYSERVICEINITDATA_COUNT);
        CallerInfo callerInfoKey = UmpUtil.getInstance().start(UmpKeyConstant.DEFAULT_ABSTRACTMYSERVICEINITDATA_COUNT+"_"+key);
        try {
            int i = beenCount(param);
            if (StringUtil.isEmpty(key)){
                return;
            }
            param.getCountMap().put(key,i);
            logger.info("AbstractMyServiceInitData.key={},count={}", key,JsonUtil.toJSONString(param.getCountMap()));
        } catch (Exception e) {
            //执行失败，不抛异常，仅做可用率报警
            if(Objects.nonNull(callerInfo)){
                UmpUtil.getInstance().error(callerInfo);
            }
            if(Objects.nonNull(callerInfoKey)){
                UmpUtil.getInstance().error(callerInfoKey);
            }
        } finally {
            if(Objects.nonNull(callerInfo)){
                UmpUtil.getInstance().end(callerInfo);
            }
            if(Objects.nonNull(callerInfoKey)){
                UmpUtil.getInstance().end(callerInfoKey);
            }
        }
    }

    @Override
    public void initData(MyServiceParam param, List<String> listConfig, MyDoctorServiceListNewDTO dto) {
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.DEFAULT_ABSTRACTMYSERVICEINITDATA_INITDATA);
        CallerInfo callerInfoKey = UmpUtil.getInstance().start(UmpKeyConstant.DEFAULT_ABSTRACTMYSERVICEINITDATA_INITDATA+"_"+key);
        //计算当前数据源分页条件
        MyServiceParam myServiceParam = null;
        try {
            myServiceParam = dataSource(param,listConfig);
            logger.info("AbstractMyServiceInitData.key={},initData={}",key,JsonUtil.toJSONString(myServiceParam));
            if (myServiceParam == null){
                //无需加载当前数据源提供的业务数据
                return;
            }
            beenInitData(myServiceParam,dto);
        } catch (Exception e) {
            //执行失败，不抛异常，仅做可用率报警
            if(Objects.nonNull(callerInfo)){
                UmpUtil.getInstance().error(callerInfo);
            }
            if(Objects.nonNull(callerInfoKey)){
                UmpUtil.getInstance().error(callerInfoKey);
            }
        } finally {
            if(Objects.nonNull(callerInfoKey)){
                UmpUtil.getInstance().end(callerInfoKey);
            }
            if(Objects.nonNull(callerInfo)){
                UmpUtil.getInstance().end(callerInfo);
            }
        }
    }

    /**
     * 内存分页
     * @param param
     * @param list
     * @return
     */
    public List dataLimit(MyServiceParam param, List list){
        List ts = null;
        //计算开始位置(第一页从1开始)
        int startNum = (param.getPageNum() - 1) * param.getPageSize() + param.getStartDeviation();
        //计算结束为止
        int endNum = ((param.getPageNum()) * param.getPageSize());
        if (CollectionUtil.isNotEmpty(list)){

            ts = list.subList(startNum,endNum);
        }
        return ts;
    }

    public static void main(String[] args) {
        List<String> stringList = Arrays.asList("a", "b","c");
        AbstractMyServiceInitData abstractMyServiceInitData = new AbstractMyServiceInitData() {
            @Override
            protected int beenCount(MyServiceParam param) {
                return 0;
            }

            @Override
            protected void beenInitData(MyServiceParam param, MyDoctorServiceListNewDTO dto) {

            }
        };
        abstractMyServiceInitData.key="b";
        MyServiceParam param = new MyServiceParam();
        param.setUserPin("adasd");
        param.setPageNum(1);
        param.setPageSize(1);
        param.setStartDeviation(0);
        Map<String,Integer> map = new HashMap<>();

        map.put("a",0);
        map.put("b",1);
        map.put("c",10);
        param.setCountMap(map);
        MyServiceParam myServiceParam = abstractMyServiceInitData.dataSource(param, stringList);

        System.out.println(myServiceParam);
    }

    public MyServiceParam dataSource(MyServiceParam param, List<String> listConfig) {
        if (!listConfig.contains(key)){
            //不在配置内  不加载
            return null;
        }

        //数据源无无数   立即停止加载
        Map<String, Integer> countMap = param.getCountMap();
        int keyCount = countMap.get(key);
        if (keyCount < 1){
            return null;
        }
        Integer sum = countMap.values().stream().reduce(Integer::sum).orElse(0);
        if (sum < 1){
            return null;
        }

        Integer pageNum = param.getPageNum();
        Integer pageSize = param.getPageSize();
        int startDeviation = 0;
        //统一数据条数定义   从1开始
        //计算开始位置(第一页从1开始)
        int startNum = (pageNum - 1) * pageSize + 1;
        //计算结束为止i
        int endNum = ((pageNum) * pageSize);

        //计算用户获取数据所在数据源，左右取交集
        Set<String> resSet = new HashSet<>();
        Set<String> leftSourceList = new HashSet<>();
        Set<String> rightSourceList = new HashSet<>();
        Integer index = 0;
        for (String s : listConfig) {
            //a b c d e 各2条数据
            //1 3 5 7 9 转换统一index
            //3<5=起始位在b数据源
            if (endNum > (index)){
                rightSourceList.add(s);
            }
            index = index + countMap.get(s);
            if (startNum <= (index)){
                leftSourceList.add(s);
            }
        }
        resSet.addAll(leftSourceList);
        resSet.retainAll(rightSourceList);

        if (!resSet.contains(key)){
            return null;
        }
        //当前数据源始末位置
        //获取当前数据源之前的所有数据源（不含当前） 计算当前数据源是否需要被加载
        int i = listConfig.indexOf(key);
        List<String> collect = listConfig.stream().limit(i).collect(Collectors.toList());

        Integer beforeCount = collect.stream().map(e -> countMap.get(e)).reduce(Integer::sum).orElse(0);
        Integer afterCount = beforeCount + keyCount;
        //4种情况
        //1 startNum <= beforeCount &&  endNum < afterCount
        if (startNum <= (beforeCount+1) && endNum < (afterCount)){
            //该页取前几个
            int i1 = endNum - beforeCount;
            pageNum = 1;
            pageSize = i1;
        }
        //2 startNum <= beforeCount  && endNum >= afterCount
        if (startNum <= (beforeCount+1) && endNum >= (afterCount)){
            int i1 = keyCount;
            pageNum = 1;
            pageSize = i1;
        }
        //3 startNum > beforeCount  && endNum >= afterCount
        if (startNum > (beforeCount+1) && endNum >= (afterCount)){
            int out = startNum-(beforeCount+1);
            pageSize = pageSize > keyCount ? keyCount : pageSize;
            //余数大于用户pagesize
            int i1 = pageSize;
            int i2 = keyCount % pageSize;
            while (i2 < pageSize){
                i1++;
                i2 = keyCount % i1;
                if (i2 == 0){
                    break;
                }
            }
            pageSize = i1;
            pageNum = out/pageSize+1;
            //初始位偏移量
            startDeviation = out-(pageNum-1)*pageSize;

        }
        //4 startNum > beforeCount  && endNum < afterCount
        if (startNum > (beforeCount+1) && endNum < (afterCount)){
            int out = startNum-(beforeCount+1);
            int i3 = endNum - beforeCount;
            pageSize = pageSize > i3 ? i3 : pageSize;
            //余数大于用户pagesize
            int i1 = pageSize;
            int i2 = i3 % pageSize;
            while (i2 < pageSize){
                i1++;
                i2 = i3 % i1;
                if (i2 == 0){
                    break;
                }
            }
            pageSize = i1;
            pageNum = out/pageSize+1;
            //初始位偏移量
            startDeviation = out-(pageNum-1)*pageSize;

        }
        if (pageSize < NumberUtil.INTEGER_ONE){
            //每页条数小于1 = 不加载
            return null;
        }
        MyServiceParam myServiceParam = new MyServiceParam();
        myServiceParam.setUserPin(param.getUserPin());
        myServiceParam.setPageNum(pageNum);
        myServiceParam.setPageSize(pageSize);
        myServiceParam.setTenantType(param.getTenantType());
        myServiceParam.setOldPageSize(param.getPageSize());
        myServiceParam.setStartDeviation(startDeviation);
        myServiceParam.setCountMap(countMap);

        return myServiceParam;
    }

    protected abstract int beenCount(MyServiceParam param);

    protected abstract void beenInitData(MyServiceParam param,MyDoctorServiceListNewDTO dto);
}
