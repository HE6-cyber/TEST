package com.jd.newnethp.diag.front.center.service.vega.faas.patientInfo;

import com.jd.jr.cis.user.export.vo.CustomerExInfoVo;
import com.jd.jr.cis.user.export.vo.GetUserAuthInfoResponse;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.LogSDKUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.rpc.usersdk.UserInfoSDKService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import groovy.lang.Binding;
import org.apache.commons.lang.BooleanUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

/**
 * https://joyspace.jd.com/pages/J3dFrQJ4uOAX4jCDhXJT
 * @author xuheng
 * @Classname FrontFassUserAuthInfoScript
 * @Description 获取用户实名信息--前置检查pin是否已有档案
 * @Date 2024/12/17 17:28
 */
public class FrontFassUserAuthInfoScript extends SingletonScript {
    @Autowired
    private PatientHealthRecordRpc patientHealthRecordRpc;
    @Autowired
    private UserInfoSDKService userInfoSDKService;

    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private ThreadPoolExecutor asyncThreadPoolTaskExecutor;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassUserAuthInfoScript->param={}", JsonUtil.toJSONString(binding));
        String logId = MDC.get(SystemConstant.RX_LOGID);
        String traceId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
        logger.info("FrontFassUserAuthInfoScript->logId={},traceId={}",logId,traceId);
        // 创建一个空的 HashMap 对象，用于存储最终的结果。
        Map<String, Object> result = new HashMap<>();

        // 从 binding 对象中获取 PIN 。
        String pin = null;
        if (binding.hasVariable("pin")){
            pin = (String) binding.getVariable("pin");
        }

        // 如果 PIN 为空或只包含空格，直接返回 null。
        if (StringUtil.isBlank(pin)){
            return null;
        }
        result.put("userProtocolSwitch",false);
        // 使用 CompletableFuture 异步获取患者信息列表。
//        CompletableFuture<List<IntHosPatientInfoDTO>> futurePatientList = getPatientInfoList(pin);
        // 使用 patientHealthRecordRpc 对象获取与该 PIN 相关的患者信息列表。
        List<IntHosPatientInfoDTO> intHosPatientInfoDTOS = patientHealthRecordRpc.getPatientInfoList(pin);

        // 如果患者信息列表不为空，直接返回 null。
        if (CollectionUtil.isNotEmpty(intHosPatientInfoDTOS)){
            return result;
        }

        // 使用 grayscaleService 对象进行灰度测试，获取测试结果。
        PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(pin, "FrontFassUserAuthInfoScriptAB", null, false);

        // 将灰度测试的结果添加到 result 映射中。
        result.put("touchstoneResult",pageTouchstoneResult);
        if (!BooleanUtils.isTrue(pageTouchstoneResult.getGrayscaleResultBool())){
            return result;
        }
        // 使用 CompletableFuture 异步获取用户的认证名称。
//        CompletableFuture<GetUserAuthInfoResponse> futureUserAuth = getUserAuthName(pin);
        // 使用 CompletableFuture 异步获取用户的扩展信息。
//        CompletableFuture<CustomerExInfoVo> futureCustomerExInfo = getCustomerExInfo(pin);
        // 使用 userInfoSDKService 对象获取用户的认证名称。
        GetUserAuthInfoResponse userAuth = userInfoSDKService.getUserAuthName(pin);
//        GetUserAuthInfoResponse userAuth = null;
//        CustomerExInfoVo customerExInfo = null;
//        try {
//            userAuth = futureUserAuth.get(500, TimeUnit.MILLISECONDS);
//            customerExInfo = futureCustomerExInfo.get(500, TimeUnit.MILLISECONDS);
//        } catch (Exception e) {
//            logger.error("FrontFassUserAuthInfoScript->getCompletableFuture error",e);
//        }
        // 如果患者信息列表不为空且用户的认证名称不为空或不只包含空格，检查患者信息列表中是否存在与用户的认证名称相同的患者。
//        if (CollectionUtil.isNotEmpty(intHosPatientInfoDTOS) && userAuth != null && StringUtil.isNotBlank(userAuth.getName())){
//            boolean exist = intHosPatientInfoDTOS.stream()
//                    .anyMatch(patient -> userAuth.getName().equals(patient.getPatientName()));
//            if (exist){
//                // 如果存在，直接返回 result。
//                return result;
//            }
//        }

        IntHosPatientInfoDTO intHosPatientInfoDTO = new IntHosPatientInfoDTO();
        result.put("realPatientInfo",intHosPatientInfoDTO);
        // 如果用户的认证名称不为空或不只包含空格，将其作为患者的姓名添加到 result 映射中。
        if (userAuth != null &&  StringUtil.isNotBlank(userAuth.getName())){
            intHosPatientInfoDTO.setPatientName(userAuth.getName());
        }

        // 使用 userInfoSDKService 对象获取用户的扩展信息。
        CustomerExInfoVo customerExInfo = userInfoSDKService.getCustomerExInfo(pin);

        // 如果用户的扩展信息不为空且生日或性别不为空或不只包含空格，将其添加到 result 映射中。
        if (customerExInfo!= null && StringUtil.isNotBlank(customerExInfo.getBirthday())){
            intHosPatientInfoDTO.setBirthday(customerExInfo.getBirthday());
        }
        if (customerExInfo!= null && StringUtil.isNotBlank(customerExInfo.getSex())){
            intHosPatientInfoDTO.setSex(Integer.valueOf(customerExInfo.getSex()));
        }

        // 最终返回包含所有信息的 result 映射对象。
        return result;
    }

    private CompletableFuture<CustomerExInfoVo> getCustomerExInfo(String pin) {
        String logId = MDC.get(SystemConstant.RX_LOGID);
        String traceId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
        return CompletableFuture.supplyAsync(() -> {
            try{
                long startTime = System.currentTimeMillis();
                LogSDKUtil.setTraceId(logId, traceId);
                CustomerExInfoVo customerExInfo = userInfoSDKService.getCustomerExInfo(pin);
                long endTime = System.currentTimeMillis();
                logger.info("FrontFassUserAuthInfoScript.getCustomerExInfo useTime={}",endTime-startTime);
                return customerExInfo;
            }catch (Throwable e){
                logger.error("FrontFassUserAuthInfoScript.getCustomerExInfo.error 执行异常",e);
            }finally {
                LogSDKUtil.setTraceIdNull();
            }
            return null;
        }, PfinderContext.executorServiceWrapper(asyncThreadPoolTaskExecutor));
    }

    private CompletableFuture<GetUserAuthInfoResponse> getUserAuthName(String pin) {
        String logId = MDC.get(SystemConstant.RX_LOGID);
        String traceId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
        return CompletableFuture.supplyAsync(() -> {
            try{
                long startTime = System.currentTimeMillis();
                LogSDKUtil.setTraceId(logId, traceId);
                GetUserAuthInfoResponse userAuth = userInfoSDKService.getUserAuthName(pin);
                long endTime = System.currentTimeMillis();
                logger.info("FrontFassUserAuthInfoScript.getUserAuthName useTime={}",endTime-startTime);
                return userAuth;
            }catch (Throwable e){
                logger.error("FrontFassUserAuthInfoScript.getUserAuthName.error 执行异常",e);
            }finally {
                LogSDKUtil.setTraceIdNull();
            }
            return null;
        }, PfinderContext.executorServiceWrapper(asyncThreadPoolTaskExecutor));
    }

    private CompletableFuture<List<IntHosPatientInfoDTO>> getPatientInfoList(String pin) {
        String logId = MDC.get(SystemConstant.RX_LOGID);
        String traceId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
        return CompletableFuture.supplyAsync(() -> {
            try{
                long startTime = System.currentTimeMillis();
                LogSDKUtil.setTraceId(logId, traceId);
                List<IntHosPatientInfoDTO> intHosPatientInfoDTOS = patientHealthRecordRpc.getPatientInfoList(pin);
                long endTime = System.currentTimeMillis();
                logger.info("FrontFassUserAuthInfoScript.getPatientInfoList useTime={}",endTime-startTime);
                return intHosPatientInfoDTOS;
            }catch (Throwable e){
                logger.error("FrontFassUserAuthInfoScript.getPatientInfoList.error 执行异常",e);
            }finally {
                LogSDKUtil.setTraceIdNull();
            }
            return null;
        }, PfinderContext.executorServiceWrapper(asyncThreadPoolTaskExecutor));
    }
}
