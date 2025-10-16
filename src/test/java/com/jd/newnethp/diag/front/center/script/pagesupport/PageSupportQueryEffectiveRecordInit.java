package com.jd.newnethp.diag.front.center.script.pagesupport;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.EnvUtil;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.core.annotation.JsfActuator;
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class PageSupportQueryEffectiveRecordInit extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @JsfActuator(export = "com.jd.newnethp.media.diag.export.media.RecordExport", alias = "jdhyf", token = "123456")
    private JsfActuatorProxy recordExportYf;

    @JsfActuator(export = "com.jd.newnethp.media.diag.export.media.RecordExport", alias = "yanfa03_online", token = "12345666")
    private JsfActuatorProxy recordExportOl;

    @Autowired
    private EnvUtil envUtil;


    @Override
    public Object run(Binding binding) {
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JSONObject param = JsonUtil.parseObject(JsonUtil.toJSONString(paramObj));
        if(Objects.isNull(param)){
            return null;
        }
        JSONObject contextParam = param.getJSONObject("contextParam");
        if(Objects.isNull(contextParam)){
            return null;
        }
        JSONObject diagInfoJson = contextParam.getJSONObject("diagInfo");
        if(Objects.isNull(diagInfoJson)){
            return null;
        }
        DiagInfoDTO diagInfo = JsonUtil.parseObject(contextParam.getString("diagInfo"), DiagInfoDTO.class);
        Integer businessScene =  0;
        if (diagInfo.getInnerBusinessDataInfo() != null) {
            businessScene = diagInfo.getInnerBusinessDataInfo().getBusinessScene();
        }
        if(!Arrays.asList(69, 320, 499, 507).contains(businessScene)){
            return null;
        }
        JSONObject init = new JSONObject();

        String[] parameterTypes = new String[]{"com.jd.medicine.b2c.base.export.domain.RxClientDTO", "com.jd.newnethp.media.diag.export.media.param.QueryEffectiveRecordParam"};
        // 参数对象
        Map checkRequest = new HashMap();
        checkRequest.put("businessId", diagInfo.getPlatformDiagId().toString());
        checkRequest.put("businessType", "10");
        checkRequest.put("queryMobile", false);
        checkRequest.put("queryVideo", true);
        //单位：秒
        checkRequest.put("talkedTime", 120);
        checkRequest.put("roles", Arrays.asList(3,6,7));
        Object[] args = new Object[]{ClientUtil.getRxClientDTO(""), checkRequest};
        logger.info("PageSupportQueryEffectiveRecordInit->run,checkRequest={}", JsonUtil.toJSONString(checkRequest));
        JsfActuatorProxy jsfActuatorProxy = this.envUtil.isYfb() ? recordExportYf : recordExportOl;
        Object jsfResultObj = jsfActuatorProxy.generalizationInvoke("queryEffectiveRecord", parameterTypes, args);
        logger.info("PageSupportQueryEffectiveRecordInit->run,jsfResultObj={}", JsonUtil.toJSONString(jsfResultObj));
        if(jsfResultObj == null){
            return null;
        }
        JSONObject result = JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj));
        if (Objects.equals(result.getString("code"), BusinessErrorCode.SUCCESS.getCode()) && Objects.equals(result.getBoolean("data"), true)){
            init.put("queryEffectiveRecordResult", true);
        }
        return init;
    }
}
