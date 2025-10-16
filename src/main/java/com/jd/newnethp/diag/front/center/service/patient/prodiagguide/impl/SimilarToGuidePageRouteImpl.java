package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.googlecode.aviator.AviatorEvaluator;
import com.jd.medicine.b2c.base.export.error.ErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.doctor.side.front.export.exception.BusinessExceptionCode;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.export.patient.gw.prodiagguide.ProDiagGuideResultDTO;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagGuideRoute;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagDetailExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 类似导诊页面路由统一处理
 * @author zhangkai317
 */
@Component("similarToGuidePage")
public class SimilarToGuidePageRouteImpl implements ProDiagGuideRoute {
    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private DiagDetailExportRpc diagDetailExportRpc;

    @Resource
    private ProDiagGuideUtils proDiagGuideUtils;

    @Override
    public ProDiagGuideResultDTO screening(ProDiagGuideContext proDiagGuideContext) {
        ProDiagGuideResultDTO proDiagGuideResultDTO = new ProDiagGuideResultDTO();
        BusinessConfig businessConfig = proDiagGuideContext.getBusinessConfig();
        try{
            String specialParam = proDiagGuideContext.find(ProDiagGuideConstant.CONTEXT_PARAM_SPECIAL_PARAM,String.class);
            String configKey = ProDiagGuideConstant.PARAM_ROUTE_CONFIG+"."+specialParam+"."+ProDiagGuideConstant.PARAM_ROUTE_CONFIG_BUSINESS_ROUTE;
            List<Object> businessRouteList = businessConfig.getList(ProDiagGuideConstant.PARAM_ROUTE_CONFIG+"."+specialParam+"."+ProDiagGuideConstant.PARAM_ROUTE_CONFIG_BUSINESS_ROUTE);
            int index = -1;
            for(int i = 0;i < businessRouteList.size();i++){
                Object routeObj = businessRouteList.get(i);
                JSONObject route = JsonUtil.parseObject(JsonUtil.toJSONString(routeObj));
                if(StringUtil.isNotBlank(route.getString("ruleEl"))){
                    boolean elResult = (Boolean) AviatorEvaluator.execute(route.getString("ruleEl"), proDiagGuideContext.getContextParam(), true);
                    if(elResult){
                        index = i;
                        break;
                    }
                }else {
                    index = i;
                    break;
                }
            }
            proDiagGuideUtils.initParamBeans(proDiagGuideContext,businessConfig,specialParam+"."+ProDiagGuideConstant.PARAM_ROUTE_CONFIG_BUSINESS_ROUTE+"["+index+"]");
            // 获取ducc导诊语的duccKey
            String duccKey = businessConfig.getString(configKey+"["+index+"]."+ProDiagGuideConstant.PARAM_ROUTE_CONFIG_DUCC_KEY);
            proDiagGuideUtils.assemblyGreeting(proDiagGuideContext,duccKey,proDiagGuideResultDTO);
        }catch (Exception e){
            // 出错走兜底
            logger.error("SimilarToGuidePageRouteImpl--> 默认导诊语出错,走兜底逻辑!",e);
            throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        return proDiagGuideResultDTO;
    }
}
