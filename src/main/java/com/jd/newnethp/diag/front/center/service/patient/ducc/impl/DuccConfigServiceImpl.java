package com.jd.newnethp.diag.front.center.service.patient.ducc.impl;

import com.alibaba.fastjson.JSON;
import com.jd.abtest.sdk.entity.UserInfo;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.util.JsfResultUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.grayscale.ABTestService;
import com.jd.newnethp.diag.front.center.service.patient.ducc.DuccConfigService;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * ducc配置相关接口实现
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class DuccConfigServiceImpl implements DuccConfigService {

    @Resource
    private DuccUtil duccUtil;

    @Resource
    private ABTestService abTestService;

    @Override
    public Result<String> getDuccConfig(String duccKey, String userPin) {
        log.info("DuccConfigServiceImpl->getDuccConfig->duccKey={}, userPin={}", duccKey, userPin);
        String duccVlaue= duccUtil.getStringConfig(DuccResource.FRONT_SYSTEM, duccKey);
        if (StringUtils.isNotBlank(duccVlaue) && duccVlaue.indexOf("{") == 0) {
            Map<String, Object> duccConfigMap = JSON.parseObject(duccVlaue, Map.class);
            if (MapUtils.isNotEmpty(duccConfigMap) && Objects.nonNull(duccConfigMap.get("testId"))) {
                //配置存在实验ID走试金石实验逻辑
                try {
                    if (StringUtils.isBlank(userPin)) {
                        log.error("DuccConfigServiceImpl->getDuccConfig->duccKey={}, userPin is null", duccKey);
                    }
                    UserInfo userInfo = new UserInfo();
                    userInfo.setUserPin(StringUtil.isBlank(userPin) ? "abTest-null" : userPin);
                    String label = abTestService.getExpLabel(userInfo, duccConfigMap.get("testId").toString(), "base");
                    log.info("DuccConfigServiceImpl->getDuccConfig->label={}", label);
                    Boolean abTestResult = abTestService.getBooleanValue(duccConfigMap.get("testId").toString(), label, "result", false);
                    log.info("DuccConfigServiceImpl->getDuccConfig->abTestResult={}", abTestResult);
                    if (Objects.nonNull(abTestResult) && Objects.nonNull(duccConfigMap.get(abTestResult.toString()))) {
                        duccVlaue = duccConfigMap.get(abTestResult.toString()).toString();
                    }
                } catch (Throwable e) {
                    log.error("DuccConfigServiceImpl->getDuccConfig->error", e);
                    Profiler.businessAlarm(UmpCustomKeyConstant.DUCC_ABTEST_ERROR, System.currentTimeMillis(), String.format("DUCC ABTest 异常，实验ID：%s, 异常信息：%s", duccConfigMap.get("testId").toString(), JsonUtil.toJSONString(e)));
                    // 走兜底配置，false为老配置
                    duccVlaue = duccConfigMap.get("false").toString();
                }
            }
        }
        log.info("DuccConfigServiceImpl->getDuccConfig->duccVlaue={}", duccVlaue);
        return JsfResultUtil.buildSuccessJsfResult(duccVlaue);
    }

    @Override
    public Result<String> getDuccConfig(String duccKey, String userPin,String tenantId) {
        log.info("DuccConfigServiceImpl->getDuccConfig->duccKey={}, userPin={},tenantId={}", duccKey, userPin,tenantId);
        List<String> tenantIds =  duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.GET_INTERFACE_SUPPORT_TENANT_TYPE_LIST,String.class);
        String duccVlaue= duccUtil.getStringConfig(DuccResource.FRONT_SYSTEM, duccKey);
        if(StringUtils.isNotBlank(tenantId) && CollectionUtils.isNotEmpty(tenantIds) && tenantIds.contains(tenantId)) {
            duccVlaue= duccUtil.getStringConfig(DuccResource.FRONT_SYSTEM, duccKey+"_" + tenantId);
        }
        if (StringUtils.isNotBlank(duccVlaue) && duccVlaue.indexOf("{") == 0) {
            Map<String, Object> duccConfigMap = JSON.parseObject(duccVlaue, Map.class);
            if (MapUtils.isNotEmpty(duccConfigMap) && Objects.nonNull(duccConfigMap.get("testId"))) {
                //配置存在实验ID走试金石实验逻辑
                try {
                    if (StringUtils.isBlank(userPin)) {
                        log.error("DuccConfigServiceImpl->getDuccConfig->duccKey={}, userPin is null", duccKey);
                    }
                    UserInfo userInfo = new UserInfo();
                    userInfo.setUserPin(StringUtil.isBlank(userPin) ? "abTest-null" : userPin);
                    String label = abTestService.getExpLabel(userInfo, duccConfigMap.get("testId").toString(), "base");
                    log.info("DuccConfigServiceImpl->getDuccConfig->label={}", label);
                    Boolean abTestResult = abTestService.getBooleanValue(duccConfigMap.get("testId").toString(), label, "result", false);
                    log.info("DuccConfigServiceImpl->getDuccConfig->abTestResult={}", abTestResult);
                    if (Objects.nonNull(abTestResult) && Objects.nonNull(duccConfigMap.get(abTestResult.toString()))) {
                        duccVlaue = duccConfigMap.get(abTestResult.toString()).toString();
                    }
                } catch (Throwable e) {
                    log.error("DuccConfigServiceImpl->getDuccConfig->error", e);
                    Profiler.businessAlarm(UmpCustomKeyConstant.DUCC_ABTEST_ERROR, System.currentTimeMillis(), String.format("DUCC ABTest 异常，实验ID：%s, 异常信息：%s", duccConfigMap.get("testId").toString(), JsonUtil.toJSONString(e)));
                    // 走兜底配置，false为老配置
                    duccVlaue = duccConfigMap.get("false").toString();
                }
            }
        }
        log.info("DuccConfigServiceImpl->getDuccConfig->duccVlaue={}", duccVlaue);
        return JsfResultUtil.buildSuccessJsfResult(duccVlaue);
    }
}
