package com.jd.newnethp.diag.front.center.script;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.EnvUtil;
import com.jd.newnethp.vega.core.annotation.JsfActuator;
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 主站风控查询
 * @ClassName FrontFassDiagBindPatient
 * @Description
 * @Author lvyifan
 * @Date 2023/5/23 11:44
 * */
public class FrontFassDiagBindPatient extends SingletonScript {

    /**
     * logger
     */
    private final static Logger logger = LoggerFactory.getLogger(FrontFassDiagBindPatient.class);

    @JsfActuator(export = "com.jd.newnethp.trade.center.export.core.service.basediag.TradeDiagInfoChangeExport", alias = "jdhyf", token = "123456")
    private JsfActuatorProxy tradeDiagInfoChangeExportYf;

    @JsfActuator(export = "com.jd.newnethp.trade.center.export.core.service.basediag.TradeDiagInfoChangeExport", alias = "yanfa03_online", token = "12345666")
    private JsfActuatorProxy tradeDiagInfoChangeExportOl;

    @Autowired
    private EnvUtil envUtil;

    /**
     * 机房垂直调用获取过敏词服务
     * */
    private JsfActuatorProxy getJsfResourceSensitiveWordCheck() {
        if (envUtil.isYfb()) {
            logger.info("FrontFassDiagBindPatient->getJsfResourceSensitiveWordCheck,is yfb");
            return this.tradeDiagInfoChangeExportYf;
        } else {
            logger.info("FrontFassDiagBindPatient->getJsfResourceSensitiveWordCheck,is ol");
            return this.tradeDiagInfoChangeExportOl;
        }
    }

    /**
     * run
     * @param binding
     * @return
     */
    @Override
    public Object run(Binding binding) {
        Map variables = binding.getVariables();
        if(MapUtils.isEmpty(variables)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Map<String, Object> vegaResult = Maps.newHashMap();
        JSONObject param = new JSONObject(variables);
        Long diagId = param.getLong("diagId");
        String userPin = param.getString("pin");
        Long patientId = param.getLong("patientId");
        if(diagId == null || StringUtil.isBlank(userPin) || patientId == null){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String[] parameterTypes = new String[]{"com.jd.medicine.b2c.base.export.domain.NhpClientInfo", "com.jd.newnethp.trade.center.export.core.param.diagprocess.BindPatientParam"};
        // 参数对象
        Map checkRequest = new HashMap();
        checkRequest.put("diagId", diagId);
        checkRequest.put("userPin", userPin);
        checkRequest.put("patientId", patientId);
        Object[] args = new Object[]{ClientUtil.buildNhpClientInfo(), checkRequest};
        logger.info("FrontFassDiagBindPatient->run,checkRequest={}", JsonUtil.toJSONString(checkRequest));
        Object jsfResultObj = this.getJsfResourceSensitiveWordCheck().generalizationInvoke("bindPatient", parameterTypes, args);
        logger.info("FrontFassDiagBindPatient->run,jsfResultObj={}", JsonUtil.toJSONString(jsfResultObj));
        if(jsfResultObj == null){
            vegaResult.put("result", false);
        }
        JSONObject result = JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj));
        if (Objects.equals(result.getString("code"), BusinessErrorCode.SUCCESS.getCode()) && Objects.equals(result.getBoolean("data"), true)){
            vegaResult.put("result", true);
        }
        return vegaResult;
    }
}