package com.jd.newnethp.diag.front.center.service.vega.script;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.EnvUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.core.annotation.JsfActuator;
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 补充问诊单信息
 * ReplenishDiagInfo
 * @ClassName
 * */
public class InDiagFassReplenishDiagInfo extends SingletonScript {

    @Autowired
    private EnvUtil envUtil;

    @Resource
    private DiagInfoQueryExportRpc diagInfoRpc;


    @JsfActuator(export = "com.jd.newnethp.trade.center.export.core.service.basediag.TradeDiagInfoChangeExport", alias = "jdhyf", token = "123456")
    private JsfActuatorProxy jsfTradeDiagInfoChangeExportYf;

    @JsfActuator(export = "com.jd.newnethp.trade.center.export.core.service.basediag.TradeDiagInfoChangeExport", alias = "yanfa03_online", token = "12345666")
    private JsfActuatorProxy jsfTradeDiagInfoChangeExportOl;

    /**
     * run
     * @param binding
     * @return
     */
    @Override
    public Object run(Binding binding) {
        logger.info("InDiagFassReplenishDiagInfo->run,binding={}", JsonUtil.toJSONString(binding));
        Map variables = binding.getVariables();
        if(MapUtils.isEmpty(variables)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Map<String, Object> vegaResult = Maps.newHashMap();
        JSONObject param = new JSONObject(variables);
        Long diagId = null;
        Long orderId = null;
        if(StringUtil.isNotBlank(param.getString("diagId")) && !param.getString("diagId").equals("undefined")){
            diagId = param.getLong("diagId");
        }
        if(StringUtil.isNotBlank(param.getString("orderId")) && !param.getString("orderId").equals("undefined")){
            orderId = param.getLong("orderId");
        }
        Long patientId = param.getLong("patientId");
        String userPin = param.getString("pin");
        String diseaseDesc = param.getString("diseaseDesc");
        if((diagId == null && orderId == null) || StringUtil.isBlank(userPin) || StringUtil.isBlank(diseaseDesc)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if(diagId == null && orderId != null){
            DiagInfoDTO diagInfoByOrderIdAndPin = diagInfoRpc.getDiagInfoByOrderIdAndUserPin(orderId, userPin);
            if(diagInfoByOrderIdAndPin == null){
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            diagId = diagInfoByOrderIdAndPin.getPlatformDiagId();
        }
        String diseasePic = param.getString("diseasePic");
        List<String> picInfo =  (List<String>) param.get("picInfo");
        String videoFileKey = param.getString("videoFileKey");
        Map diagSupplyInfoParamMap = new HashMap();
        diagSupplyInfoParamMap.put("diagId", diagId);
        diagSupplyInfoParamMap.put("userPin", userPin);
        diagSupplyInfoParamMap.put("diseaseDesc", diseaseDesc);
        diagSupplyInfoParamMap.put("updateType", "supplyDescAndPatientInfo");
        Map tradeUpdatePatientInfoParamMap = new HashMap();
        tradeUpdatePatientInfoParamMap.put("patientId", patientId);
        tradeUpdatePatientInfoParamMap.put("userPin", userPin);
        diagSupplyInfoParamMap.put("patientInfoParam", tradeUpdatePatientInfoParamMap);
        Map diagParam = new HashMap();
        diagParam.put("diseasePic",diseasePic);
        diagParam.put("picInfo",picInfo);
        diagParam.put("videoFileKey",videoFileKey);
        diagSupplyInfoParamMap.put("diagParam",diagParam);
        Object[] args = new Object[]{RxClientUtil.getNhpClientInfo("updateDiagSupplyInfo",""), diagSupplyInfoParamMap};
        logger.info("InDiagFassReplenishDiagInfo->ruan,args={}", JsonUtil.toJSONString(args));
        String[] parameterTypes = new String[]{"com.jd.medicine.b2c.base.export.domain.NhpClientInfo", "com.jd.newnethp.trade.center.export.core.param.diagprocess.DiagSupplyInfoParam"};
        JsfActuatorProxy proxy = envUtil.isYfb() ? jsfTradeDiagInfoChangeExportYf : jsfTradeDiagInfoChangeExportOl;
        Object invokeReslut = proxy.generalizationInvoke("updateDiagSupplyInfo", parameterTypes, args);
        logger.info("InDiagFassReplenishDiagInfo->run,invokeReslut={}", JsonUtil.toJSONString(invokeReslut));
        JSONObject resultJson = JsonUtil.parseObject(JsonUtil.toJSONString(invokeReslut));
        boolean result = false;
        vegaResult.put("trueUrl", "https://im.healthjd.com/im/?diagId="+diagId);
        vegaResult.put("falseUrl", " https://m.healthjd.com/s/inquiry/history");
        if (Objects.equals(resultJson.getString("code"), BusinessErrorCode.SUCCESS.getCode())){
            result = resultJson.getBoolean("data");
        } else if(Objects.equals(resultJson.getString("code"), "2014282")){
            result = true;
            vegaResult.put("toast", "您已补充过信息，即将跳转问诊页面");
            vegaResult.put("result", result);
            return vegaResult;
        } else{
            throw BusinessException.asBusinessException(new RpcResultErrorCode("210054", "您已有正在进行中的服务，请到京东APP-我的-订单查看"));
        }
        vegaResult.put("toast", "抱歉，提交失败，请退出页面重试");
        if(result){
            vegaResult.put("toast", "完成病情描述，已提醒医生接诊");
        }
        vegaResult.put("result", result);
        return vegaResult;
    }

}