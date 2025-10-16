package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.SpringContextHolder;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.newnethp.diag.front.center.common.constants.FrontQuotaConstants;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.prodiagguide.ProDiagGuideResultDTO;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagConfigurable;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagGuideRoute;
import com.jd.ump.profiler.CallerInfo;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Component("beneficialIdProDiagGuide")
public class BeneficialIdProDiagGuideRouteImpl implements ProDiagGuideRoute {

    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Resource
    private ProDiagGuideUtils proDiagGuideUtils;
    @Autowired
    private ProDiagConfigurable proDiagConfigurable;

    /**
     * 日志
     */
    private final Logger logger = LogUtil.getLogger(getClass());

    /**
     * 监控提报
     */
    private static BusinessMonitor monitor = BusiLoggerFactory.getLogger();
    @Override
    public ProDiagGuideResultDTO screening(ProDiagGuideContext proDiagGuideContext) {
        String specialParam = proDiagGuideContext.find(ProDiagGuideConstant.CONTEXT_PARAM_SPECIAL_PARAM,String.class);
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.PRE_DIAG_GUIDE_DEMOTION+"_"+specialParam);
        ProDiagGuideResultDTO proDiagGuideResultDTO = new ProDiagGuideResultDTO();
        ProDiagGuideRoute defaultProDiagGuide = SpringContextHolder.getBean(ProDiagGuideConstant.DEFAULT_ROUTE_BEAN);
        BusinessConfig businessConfig = proDiagGuideContext.getBusinessConfig();
        try{
            proDiagGuideUtils.initParamBeans(proDiagGuideContext,businessConfig,ProDiagGuideConstant.PARAM_ROUTE_CONFIG_BENEFICIAL);
            UserBeneficialDTO userBeneficialDTO = proDiagGuideContext.find(ProDiagGuideConstant.CONTEXT_PARAM_COMMON_BENEFICIAL,UserBeneficialDTO.class);
            List<Integer> defaultProviderList = businessConfig.getList(ProDiagGuideConstant.PARAM_ROUTE_CONFIG+"."+ProDiagGuideConstant.PARAM_ROUTE_CONFIG_BENEFICIAL+"."+ProDiagGuideConstant.PARAM_ROUTE_CONFIG_BENEFICIAL_DEFAULT_PROVIDER);
            if(CollectionUtil.isNotEmpty(defaultProviderList) && defaultProviderList.contains(userBeneficialDTO.getBeneficialProvider())){
                logger.info("BeneficialIdProDiagGuideRouteImpl-->screening 是plus或新人权益走默认导诊语!");
                return defaultProDiagGuide.screening(proDiagGuideContext);
            }
            String duccKey = businessConfig.getString(ProDiagGuideConstant.PARAM_ROUTE_CONFIG+"."+ProDiagGuideConstant.PARAM_ROUTE_CONFIG_BENEFICIAL+"."+ProDiagGuideConstant.PARAM_ROUTE_CONFIG_DUCC_KEY);
            proDiagGuideUtils.assemblyGreeting(proDiagGuideContext,duccKey,proDiagGuideResultDTO);
            if(CollectionUtil.isEmpty(proDiagGuideResultDTO.getGreetings())){
                Map data = Maps.newHashMap();
                data.put("sourceScene",specialParam);
                data.put("demotionScene",ProDiagGuideConstant.PARAM_ROUTE_CONFIG_DEFAULT);
                data.put("process","old");
                monitor.infoBusiness(BusiTagMonitor.builder()
                        .classMethods("BeneficialIdProDiagGuideRouteImpl.screening")
                        .businessData(data)
                        .level("2")
                        .userPin(proDiagGuideContext.getUserPin())
                        .businessQuota(FrontQuotaConstants.QUOTA_PRE_DIAG_SCENE_DEMOTION)
                        .build());
                // 判断上下文中非默认场景 且要报警
                if (proDiagConfigurable.isAlarmWarning(specialParam)){
                    proDiagGuideUtils.demotionWarning(proDiagGuideContext.getUserPin(), specialParam);
                    UmpUtil.getInstance().end(callerInfo);
                }

                proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_DEMOTION_FLAG,1);
                logger.info("BeneficialIdProDiagGuideRouteImpl-->screening 权益类组装导诊语为空,走默认导诊语!");
                return defaultProDiagGuide.screening(proDiagGuideContext);
            }
        }catch (Exception e){
            Map data = Maps.newHashMap();
            data.put("sourceScene",specialParam);
            data.put("demotionScene",ProDiagGuideConstant.PARAM_ROUTE_CONFIG_DEFAULT);
            data.put("errorMsg",e.getMessage());
            data.put("process","old");
            monitor.infoBusiness(BusiTagMonitor.builder()
                    .classMethods("BeneficialIdProDiagGuideRouteImpl.screening")
                    .businessData(data)
                    .level("2")
                    .userPin(proDiagGuideContext.getUserPin())
                    .businessQuota(FrontQuotaConstants.QUOTA_PRE_DIAG_SCENE_DEMOTION)
                    .build());
            if (proDiagConfigurable.isAlarmWarning(specialParam)){
                proDiagGuideUtils.demotionWarning(proDiagGuideContext.getUserPin(), specialParam);
                UmpUtil.getInstance().end(callerInfo);
            }
            logger.info("BeneficialIdProDiagGuideRouteImpl-->screening 权益相关预导诊语获取失败走默认导诊语!");
            proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_DEMOTION_FLAG,1);
            return defaultProDiagGuide.screening(proDiagGuideContext);
        }
       return proDiagGuideResultDTO;
    }
}
