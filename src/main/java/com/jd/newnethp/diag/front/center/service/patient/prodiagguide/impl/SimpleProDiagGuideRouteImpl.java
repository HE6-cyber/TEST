package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.SpringContextHolder;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.newnethp.diag.front.center.common.constants.FrontQuotaConstants;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.prodiagguide.ProDiagGuideResultDTO;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagConfigurable;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagGuideRoute;
import com.jd.ump.profiler.CallerInfo;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 简单的预问诊指导处理--只根据入参
 * @author zhangkai317
 */
@Component("simpleProDiagGuide")
public class SimpleProDiagGuideRouteImpl implements ProDiagGuideRoute {
    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Resource
    private ProDiagGuideUtils proDiagGuideUtils;

    @Autowired
    private ProDiagConfigurable proDiagConfigurable;

    /**
     * 监控提报
     */
    private static BusinessMonitor monitor = BusiLoggerFactory.getLogger();
    @Override
    public ProDiagGuideResultDTO screening(ProDiagGuideContext proDiagGuideContext) {
        ProDiagGuideRoute defaultProDiagGuide = SpringContextHolder.getBean(ProDiagGuideConstant.DEFAULT_ROUTE_BEAN);
        Boolean throwError = false;
        String specialParam = proDiagGuideContext.find(ProDiagGuideConstant.CONTEXT_PARAM_SPECIAL_PARAM,String.class);
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.PRE_DIAG_GUIDE_DEMOTION+"_"+specialParam);
        try{
//            logger.info("SimpleProDiagGuideRouteImpl-->screening context:{}",JsonUtil.toJSONString(proDiagGuideContext));
            ProDiagGuideResultDTO proDiagGuideResultDTO = new ProDiagGuideResultDTO();
            BusinessConfig businessConfig = proDiagGuideContext.getBusinessConfig();
            throwError = businessConfig.getBoolean(ProDiagGuideConstant.PARAM_ROUTE_CONFIG+"."+specialParam+"."+ProDiagGuideConstant.PARAM_ROUTE_CONFIG_THROW_ERROR);
            proDiagGuideUtils.initParamBeans(proDiagGuideContext,businessConfig,specialParam);
            // 获取ducc导诊语的duccKey
            String duccKey = businessConfig.getString(ProDiagGuideConstant.PARAM_ROUTE_CONFIG+"."+specialParam+"."+ProDiagGuideConstant.PARAM_ROUTE_CONFIG_DUCC_KEY);
            proDiagGuideUtils.assemblyGreeting(proDiagGuideContext,duccKey,proDiagGuideResultDTO);
            if(CollectionUtil.isEmpty(proDiagGuideResultDTO.getGreetings())){

                // 判断上下文中非默认场景 且要报警
                if (proDiagConfigurable.isAlarmWarning(specialParam)){
                    proDiagGuideUtils.demotionWarning(proDiagGuideContext.getUserPin(), specialParam);
                    UmpUtil.getInstance().end(callerInfo);
                }

                if(throwError != null && throwError){
                    throw BusinessException.asBusinessException(AppBusinessErrorCode.GUIDE_ERROR);
                }
                Map data = Maps.newHashMap();
                data.put("sourceScene",specialParam);
                data.put("demotionScene",ProDiagGuideConstant.PARAM_ROUTE_CONFIG_DEFAULT);
                data.put("process","old");
                monitor.infoBusiness(BusiTagMonitor.builder()
                        .classMethods("SimpleProDiagGuideRouteImpl.screening")
                        .businessData(data)
                        .level("2")
                        .userPin(proDiagGuideContext.getUserPin())
                        .businessQuota(FrontQuotaConstants.QUOTA_PRE_DIAG_SCENE_DEMOTION)
                        .build());
                logger.info("SimpleProDiagGuideRouteImpl-->screening 简单导诊语配置为空,走默认导诊语!");
                proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_DEMOTION_FLAG,1);
                return defaultProDiagGuide.screening(proDiagGuideContext);
            }
            return proDiagGuideResultDTO;
        }catch (Exception e){

            if (proDiagConfigurable.isAlarmWarning(specialParam)){
                proDiagGuideUtils.demotionWarning(proDiagGuideContext.getUserPin(), specialParam);
                UmpUtil.getInstance().end(callerInfo);
            }
            if(throwError != null && throwError){
                throw BusinessException.asBusinessException(AppBusinessErrorCode.GUIDE_ERROR);
            }
            Map data = Maps.newHashMap();
            data.put("sourceScene",specialParam);
            data.put("demotionScene",ProDiagGuideConstant.PARAM_ROUTE_CONFIG_DEFAULT);
            data.put("process","old");
            monitor.infoBusiness(BusiTagMonitor.builder()
                    .classMethods("SimpleProDiagGuideRouteImpl.screening")
                    .businessData(data)
                    .level("2")
                    .userPin(proDiagGuideContext.getUserPin())
                    .businessQuota(FrontQuotaConstants.QUOTA_PRE_DIAG_SCENE_DEMOTION)
                    .build());
            logger.info("SimpleProDiagGuideRouteImpl-->screening 简单导诊语获取失败", e);
            proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_DEMOTION_FLAG,1);
            return defaultProDiagGuide.screening(proDiagGuideContext);
        }

    }
}
