package com.jd.newnethp.diag.front.center.script.pagesupport;


import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.EnvUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.patient.pennant.PennantService;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.core.annotation.JsfActuator;
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.CallerInfo;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;


/**
 * 试金石切量
 * @date 2023-04-25 01:34
 */
public class PageSupportPennantUpInit extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportPennantUpInit.class);


    @Autowired
    private PennantService pennantService;

    @Autowired
    private EnvUtil envUtil;


    @JsfActuator(export = "com.jd.newnethp.diag.front.center.export.patient.pennant.PennantServiceExport", alias = "jdhyf_im", token = "123456")
    private JsfActuatorProxy jsfPennantYf;

    @JsfActuator(export = "com.jd.newnethp.diag.front.center.export.patient.pennant.PennantServiceExport", alias = "yanfa03_online", token = "12345666")
    private JsfActuatorProxy jsfPennantOl;

    @Override
    public Object run(Binding binding) {
        JSONObject init = new JSONObject();
        init.put("isPennant", false);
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
        //Boolean patient = pennantService.getDoctorPennantVisibleStatusByDoctorId(diagInfo.getReceptionDoctorId() != null ? diagInfo.getReceptionDoctorId() : diagInfo.getDoctorId(), "patient");

        JSONObject imPage = this.getGiftSwitchParam(diagInfo, "IMPage", contextParam);
//        Boolean imPageswitchStatus = imPage.getBoolean("switchStatus");
//        String bubbleText = imPage.getString("bubbleText");
//        String bubbleTextShort = imPage.getString("bubbleTextShort");
        JSONObject imEvaluationCard = this.getGiftSwitchParam(diagInfo, "IMEvaluationCard", contextParam);
        init.put("imPage", imPage);
        init.put("imEvaluationCard", imEvaluationCard);

        init.put("isPennant", imPage.getBoolean("switchStatus"));
        return init;
    }



    private JSONObject getGiftSwitchParam(DiagInfoDTO diagInfo, String page, JSONObject contextParam){
        CallerInfo callerInfo = UmpUtil.getInstance().start("newnethpfront.export.PageSupportPennantUpInit.getGiftSwitchParam");
        try {
            JsfActuatorProxy jsfActuatorProxy = envUtil.isYfb() ? jsfPennantYf : jsfPennantOl;
            String[] parameterTypes = new String[]{"com.jd.medicine.b2c.base.export.domain.NhpClientInfo", "java.lang.String", "com.jd.newnethp.diag.front.center.export.patient.gw.dto.floating.FloatingParam"};
            Map param = new HashMap<>();
            param.put("userPin", diagInfo.getUserPin());
            param.put("channel", contextParam.getInteger("channel"));
            param.put("page", page);//IM页评价卡片：IMEvaluationCard，IM按钮：IMPage
            param.put("tenantId", diagInfo.getTenantType());
            param.put("doctorIds", Arrays.asList(diagInfo.getReceptionDoctorId() != null ? diagInfo.getReceptionDoctorId() : diagInfo.getDoctorId()));
            param.put("source", diagInfo.getSubsystemDiagSource());
            logger.info("PageSupportPennantUpInit->getGiftSwitchParamImButton,param={}", JsonUtil.toJSONString(param));
            // 参数对象
            Object[] args = new Object[]{ClientUtil.buildClientInfo(null), "patient", param};
            Object jsfResultObj = jsfActuatorProxy.generalizationInvoke("getGiftSwitchParam", parameterTypes, args);
            logger.info("PageSupportPennantUpInit->getGiftSwitchParam,jsfResultObj={}", JsonUtil.toJSONString(jsfResultObj));
            if(jsfResultObj == null){
                return null;
            }
            JSONObject result = JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj));
            JSONArray dataJson = result.getJSONArray("data");
            if (Objects.equals(result.getString("code"), BusinessErrorCode.SUCCESS.getCode()) && CollectionUtil.isEmpty(dataJson)){
                return null;
            }
            JSONObject data = dataJson.getJSONObject(0);
            return data;
        } catch (Throwable e) {
            logger.error("PageSupportPennantUpInit->getGiftSwitchParam,error", e);
            UmpUtil.getInstance().error(callerInfo);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }

}
