package com.jd.newnethp.diag.front.center.service.utils;

import com.jd.medicine.base.common.domain.request.JsfGwRequest;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.abutils.ABUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 设备号获取工具类
 * @author chenweixu3
 * @date 2022/6/2 10:32 AM
 **/
@Component
@Slf4j
public class DeviceNumUtil {

    /**
     * 京东APP标识
     */
    private final static String JD_APP = "jdapp";
    /**
     * 京东健康APP标识
     */
    private final static String JDH_APP = "jdhapp";
    /**
     * 京东健康APP的UUID下标位置
     */
    private final static int JDH_APP_INDEX = 4;

    /**
     * 从请求头中获取agent
     * @param request
     * @return
     */
    public static String getAgent(Map request) {
        if (request == null) {
            return null;
        }
        String agent = null;
        try {
            JsfGwRequest jsfGwRequest = new JsfGwRequest(request);
            agent = StringUtil.isNotBlank(jsfGwRequest.getUserAgent()) ? jsfGwRequest.getUserAgent() : request.get("agent").toString();
        } catch (Exception e) {}
        return agent;
    }

    /**
     * 从agent中获取到设备号
     * @param agent
     * @return
     */
    public static String getDeviceNumFromRequest(String agent) {
        if (StringUtils.isBlank(agent)) {
            return null;
        }
        String deviceNum = null;
        if (agent.startsWith(JD_APP)) {
            deviceNum = ABUtil.getUuidFromUa(agent);
        } else if (agent.startsWith(JDH_APP)) {
            List<String> agentList = Arrays.asList(agent.split(";"));
            if (!CollectionUtils.isEmpty(agentList) && agentList.size() >= 5) {
                deviceNum = agentList.get(JDH_APP_INDEX);
            }
        }else {
            try {
                //pc、小程序端兜底
                deviceNum = DigestUtils.md5Hex(agent);
            }catch (Exception e){
                log.error("DeviceNumUtil#getDeviceNumFromRequest,base64处理异常-error",e);
            }
        }
        return deviceNum;
    }

    public static void main(String[] args) {
        String agent = "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/127.0.0.0 Safari/537.36";
        String deviceNum = DigestUtils.md5Hex(agent);
        System.out.println(deviceNum);
    }

}