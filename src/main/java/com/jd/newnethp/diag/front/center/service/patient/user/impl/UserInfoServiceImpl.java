package com.jd.newnethp.diag.front.center.service.patient.user.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.SpringContextHolder;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.LogSDKUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.springwish.SpringWishActivityDTO;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.patient.user.UserInfoService;
import com.jd.newnethp.diag.front.center.service.patient.user.UserTagContext;
import com.jd.newnethp.diag.front.center.service.patient.user.initData.UserTagInitData;
import com.jd.newnethp.diag.front.center.service.patient.user.initData.vo.UserTagVO;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientUserExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.user.UserBasicInfoDTO;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.user.sdk.export.UserInfoExportService;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.*;

/**
 * 获取中台用户信息，从患者中心包了一层
 *
 * @author liujiangshan1
 * @date 2022-05-26 19:37
 */
@Service
public class UserInfoServiceImpl implements UserInfoService {

    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private PatientUserExportRpc patientUserExportRpc;

    @Autowired
    private UserInfoExportService userInfoExportService;

    @Resource(name = "bubbleThreadPoolTaskExecutor")
    private ExecutorService bubbleThreadPoolTaskExecutor;

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public UserBasicInfoDTO getUserBaseInfoByPin(String pin) {
        try{
            return patientUserExportRpc.getUserBaseInfoByPin(pin);
        }catch (Exception e){
            logger.info("UserInfoServiceImpl,error,",e);
            return null;
        }
    }

    @Override
    public List<UserTagVO> userTag(String userPin, String pageId) {
        logger.info("UserInfoServiceImpl->userTag,userPin={},pageId={}", userPin, pageId);
        JSONObject coreConfig = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, DuccConstant.USER_TAG_CORE_CONFIG, JSONObject.class, null);
        if(coreConfig == null || coreConfig.getJSONObject(pageId) == null){
            return null;
        }
        JSONObject pageConfig = coreConfig.getJSONObject(pageId);
        JSONArray initBeans = pageConfig.getJSONArray("initBeans");
        if(initBeans == null){
            return null;
        }
        UserTagContext userTagContext = getUserTagContext(userPin, pageId);
        List<CompletableFuture<UserTagVO>> completableFutureList = new ArrayList<>();
        for (Object initBean : initBeans) {
            CompletableFuture<UserTagVO> completableFuture = CompletableFuture.supplyAsync(() -> {
                try{
                    LogSDKUtil.setTraceId(userTagContext.getLogId(), userTagContext.getNhpTraceLogId());
                    UserTagInitData userTagInitData = SpringContextHolder.getBean(initBean.toString());
                    UserTagVO userTagVO = userTagInitData.initData(userTagContext);
                    return userTagVO;
                } catch (Throwable e){
                    logger.error("UserInfoServiceImpl--> executeInitBeans error 执行异常,errorBean:{}",initBean,e);
                }finally {
                    LogSDKUtil.setTraceIdNull();
                }
                return null;
            }, PfinderContext.executorServiceWrapper(bubbleThreadPoolTaskExecutor));
            completableFutureList.add(completableFuture);
        }
        List<UserTagVO> userTagVOList = new ArrayList<>();
        for (CompletableFuture<UserTagVO> userTagVOCompletableFuture : completableFutureList) {
            try {
                UserTagVO userTagVO = userTagVOCompletableFuture.get(500, TimeUnit.MILLISECONDS);
                if(userTagVO != null) {
                    userTagVOList.add(userTagVO);
                }
            } catch (Throwable e) {
                logger.error("UserInfoServiceImpl->userTag,error", e);
            }
        }
        logger.info("UserInfoServiceImpl->userTag,userTagVOList={}", JsonUtil.toJSONString(userTagVOList));
        return userTagVOList;
    }

    private UserTagContext getUserTagContext(String userPin, String pageId){
        UserTagContext userTagContext = new UserTagContext();
        userTagContext.setPageId(pageId);
        userTagContext.setUserPin(userPin);
        if (StringUtil.isNotBlank(MDC.get(SystemConstant.RX_LOGID))) {
            userTagContext.setLogId(MDC.get(SystemConstant.RX_LOGID));
        }
        if(StringUtil.isNotBlank(MDC.get(SystemConstant.NHP_TRACE_LOGID))){
            userTagContext.setNhpTraceLogId(MDC.get(SystemConstant.NHP_TRACE_LOGID));
        }
        return userTagContext;
    }
}
