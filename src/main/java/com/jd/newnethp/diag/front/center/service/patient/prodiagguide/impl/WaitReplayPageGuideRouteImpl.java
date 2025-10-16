package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.googlecode.aviator.AviatorEvaluator;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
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
 * 待接诊页面话术
 * @author zhangkai317
 */
@Component("waitReplayDiagGuide")
public class WaitReplayPageGuideRouteImpl implements ProDiagGuideRoute {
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
            Map<String,Object> param = proDiagGuideContext.getParamMap();
            Long diagId = param.get("diagId") == null ? null : Long.valueOf(param.get("diagId")+"");
            Long orderId = param.get("orderId") == null ? null : Long.valueOf(param.get("orderId")+"");
            DiagDetailDTO diagDetailDTO = null;
            if(diagId != null){
                diagDetailDTO = diagDetailExportRpc.getNethpDiagDetailByDiagId(diagId,proDiagGuideContext.getUserPin());
            }else if(orderId != null){
                diagDetailDTO = diagDetailExportRpc.getNethpDiagDetailByOrderId(orderId,proDiagGuideContext.getUserPin());
            }
            if(diagDetailDTO != null){
                String businessData = diagDetailDTO.getDiagInfoDTO().getBusinessData();
                JSONObject businessDataJson = new JSONObject();
                if(StringUtil.isNotBlank(businessData)){
                    businessDataJson = JsonUtil.parseObject(businessData);
                }
                proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_INFO,diagDetailDTO.getDiagInfoDTO());
                proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_EXTENDS_INFO,diagDetailDTO.getDiagExtendsInfoDTO());
                proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_INNER_BUSINESS_DATA_INFO,diagDetailDTO.getDiagInfoDTO().getInnerBusinessDataInfo());
                proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_BUSINESS_DATA_INFO,businessDataJson);
                if(businessDataJson != null && businessDataJson.getString("patientWeight") != null){
                    proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_DIAG_PATIENT_WEIGHT_STRING, businessDataJson.getString("patientWeight") + "kg");
                }
                String pic = diagDetailDTO.getDiagExtendsInfoDTO().getDiseasePic();
                if(StringUtil.isNotBlank(pic)){
                    proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_DISEASE_PIC,Lists.newArrayList(StringUtil.split(pic,",")));
                }
                String specialParam = proDiagGuideContext.find(ProDiagGuideConstant.CONTEXT_PARAM_SPECIAL_PARAM,String.class);
//                String dataInfo = JsonUtil.toJSONStringWithDateFormat(diagDetailDTO.getDiagInfoDTO());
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
            }
        }catch (Exception e){
            // 出错走兜底
            logger.error("DefaultProDiagGuideRouteImpl--> 默认导诊语出错,走兜底逻辑!",e);
        }

        return proDiagGuideResultDTO;
    }
}
