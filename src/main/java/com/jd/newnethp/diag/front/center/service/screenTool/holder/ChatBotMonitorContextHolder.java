package com.jd.newnethp.diag.front.center.service.screenTool.holder;

import com.alibaba.ttl.TransmittableThreadLocal;

import java.util.HashMap;
import java.util.Map;

/**
 * @ClassName ChatBotMonitorContextHolder
 * @Author gaoyanguo3
 * @Description
 * @Date 22:00 2025/5/14
 **/
public class ChatBotMonitorContextHolder {

    private static final TransmittableThreadLocal<Map<String,Object>> monitorHolder = new TransmittableThreadLocal<>();

    /**
     * 节点执行的内部上报监控 key为nodeId
     */
    private static final TransmittableThreadLocal<Map<String,Map<String,Object>>> flowNodeMonitorHolder = new TransmittableThreadLocal<>();

    // 设置节点监控信息
    public static void setMonitorInfo(String nodeId, String key, Object value) {
        Map<String, Map<String, Object>> monitorInfo = flowNodeMonitorHolder.get();
        if (monitorInfo == null) {
            monitorInfo = new HashMap<>();
            flowNodeMonitorHolder.set(monitorInfo);
        }

        Map<String, Object> nodeMonitorData = monitorInfo.computeIfAbsent(nodeId, k -> new HashMap<>());
        nodeMonitorData.put(key, value);
    }

    public static Map<String, Object> getNodeMonitorInfo(String nodeId) {
        Map<String, Map<String, Object>> monitorInfo = flowNodeMonitorHolder.get();
        if (monitorInfo != null) {
            return monitorInfo.getOrDefault(nodeId, new HashMap<>());
        }
        return new HashMap<>();
    }

    // 获取所有节点监控信息
    public static Map<String, Map<String, Object>> getFlowMonitorInfo() {
        return flowNodeMonitorHolder.get() == null ? new HashMap<>() : flowNodeMonitorHolder.get();
    }



    public static void setMonitorInfo(Map<String,Object> monitorInfo) {
        monitorHolder.set(monitorInfo);
    }



    public static Map<String,Object> getMonitorInfo() {
        return monitorHolder.get()==null?new HashMap<>():monitorHolder.get();
    }

    public static void clear() {
        monitorHolder.remove();
        flowNodeMonitorHolder.remove();
    }

}
