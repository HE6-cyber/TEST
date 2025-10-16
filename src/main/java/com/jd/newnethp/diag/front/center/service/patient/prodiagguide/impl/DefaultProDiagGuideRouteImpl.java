package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.logging.rxlog.RxLogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.newnethp.diag.front.center.common.constants.FrontQuotaConstants;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.prodiagguide.ProDiagGuideResultDTO;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagConfigurable;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagGuideRoute;
import com.jd.ump.profiler.CallerInfo;
import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;

/**
 * 默认导诊语处理
 * @author zhangkai317
 */
@Component("defaultProDiagGuide")
public class DefaultProDiagGuideRouteImpl implements ProDiagGuideRoute {
    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Resource
    private ProDiagGuideUtils proDiagGuideUtils;

    @Autowired
    private ProDiagConfigurable proDiagConfigurable;

    @Autowired
    private DuccUtil duccUtil;

    /**
     * 监控提报
     */
    private static BusinessMonitor monitor = BusiLoggerFactory.getLogger();

    @Override
    public ProDiagGuideResultDTO screening(ProDiagGuideContext proDiagGuideContext) {
        ProDiagGuideResultDTO proDiagGuideResultDTO = new ProDiagGuideResultDTO();
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.PRE_DIAG_GUIDE_DEMOTION+"_"+ProDiagGuideConstant.PARAM_ROUTE_CONFIG_DEFAULT);
        boolean customWarning = false;
        try{
            Object sceneObj = proDiagGuideContext.getParamMap().get(ProDiagGuideConstant.PARAM_ROUTE_INQUIRY_GUIDE_SCENE);
            BusinessConfig businessConfig = proDiagGuideContext.getBusinessConfig();
            JSONObject routeAB = businessConfig.getJsonConfig(ProDiagGuideConstant.PARAM_ROUTE+"."+ProDiagGuideConstant.PARAM_ROUTE_ROUTE_AB);
            StringBuilder defaultSpecialParam = new StringBuilder(ProDiagGuideConstant.PARAM_ROUTE_CONFIG_DEFAULT);
            StringBuilder routeABSpecialParam = proDiagGuideUtils.specialParamRouteAB(defaultSpecialParam, routeAB, proDiagGuideContext);
            proDiagGuideUtils.initParamBeans(proDiagGuideContext,businessConfig,routeABSpecialParam.toString());
            // 获取ducc导诊语的duccKey
            String duccKey = businessConfig.getString(ProDiagGuideConstant.PARAM_ROUTE_CONFIG+"."+routeABSpecialParam.toString()+"."+ProDiagGuideConstant.PARAM_ROUTE_CONFIG_DUCC_KEY);
            proDiagGuideUtils.assemblyGreeting(proDiagGuideContext,duccKey,proDiagGuideResultDTO);
            if(Objects.nonNull(sceneObj)){
                // 是否匹配default(京医)场景
                Boolean haveScene = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, ProDiagGuideConstant.GUIDE_DEFAULT_SCENE_LIST, String.valueOf(sceneObj));
                if(!haveScene){
                    //不匹配置空
                    proDiagGuideResultDTO.setInquiryGuideScene(null);
                }
            }
            if (CollectionUtil.isEmpty(proDiagGuideResultDTO.getGreetings())){
                logger.info("DefaultProDiagGuideRouteImpl--> 默认导诊语出错,走兜底逻辑!");

                Map data = Maps.newHashMap();
                data.put("sourceScene",ProDiagGuideConstant.PARAM_ROUTE_CONFIG_DEFAULT);
                data.put("demotionScene","defaultProDiagGuide");
                data.put("process","old");
                monitor.infoBusiness(BusiTagMonitor.builder()
                        .classMethods("DefaultProDiagGuideRouteImpl.screening")
                        .businessData(data)
                        .level("2")
                        .userPin(proDiagGuideContext.getUserPin())
                        .businessQuota(FrontQuotaConstants.QUOTA_PRE_DIAG_SCENE_DEMOTION)
                        .build());
                proDiagGuideUtils.bottomGreeting(proDiagGuideResultDTO);
                // 判断上下文中非默认场景 且要报警
                if (proDiagConfigurable.isAlarmWarning(ProDiagGuideConstant.PARAM_ROUTE_CONFIG_DEFAULT)){
                    customWarning = true;
                    UmpUtil.getInstance().end(callerInfo);
                }
            }
        }catch (Exception e){
            Map data = Maps.newHashMap();
            data.put("sourceScene",ProDiagGuideConstant.PARAM_ROUTE_CONFIG_DEFAULT);
            data.put("demotionScene","finalDefault");
            data.put("process","old");
            monitor.infoBusiness(BusiTagMonitor.builder()
                    .classMethods("DefaultProDiagGuideRouteImpl.screening")
                    .businessData(data)
                    .level("2")
                    .userPin(proDiagGuideContext.getUserPin())
                    .businessQuota(FrontQuotaConstants.QUOTA_PRE_DIAG_SCENE_DEMOTION)
                    .build());
            if (proDiagConfigurable.isAlarmWarning(ProDiagGuideConstant.PARAM_ROUTE_CONFIG_DEFAULT)){
                customWarning = true;
                UmpUtil.getInstance().end(callerInfo);
            }
            proDiagGuideUtils.bottomGreeting(proDiagGuideResultDTO);
            logger.info("DefaultProDiagGuideRouteImpl--> 默认导诊语出错,走兜底逻辑!",e);
        }
        if(customWarning){
            proDiagGuideUtils.demotionWarning(proDiagGuideContext.getUserPin(),ProDiagGuideConstant.PARAM_ROUTE_CONFIG_DEFAULT);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_PRE_DIAG_GUIDE_DEMOTION_WARNING,
                    String.format("预问诊场景发生降级,请关注!! logId[%s], pin:[%s], 场景:[%s] ,", RxLogUtil.getCurrentLogid(),proDiagGuideContext.getUserPin(),ProDiagGuideConstant.PARAM_ROUTE_CONFIG_DEFAULT));
        }
        return proDiagGuideResultDTO;
    }
}
