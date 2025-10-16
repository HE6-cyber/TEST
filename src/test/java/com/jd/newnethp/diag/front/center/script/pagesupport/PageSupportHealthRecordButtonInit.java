package com.jd.newnethp.diag.front.center.script.pagesupport;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.utils.EnvUtil;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

public class PageSupportHealthRecordButtonInit extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private EnvUtil envUtil;

    /**
     * 档案详情页地址-预发
     */
    private final String PATIENT_HEALTH_DETAIL_YF = "https://laputa-yf.jd.com/healthRecords/recordsInfo/basicInformation?tenantUnid=8888_3_hy-patient_5_aAYUUe&patientId=";

    /**
     * 档案详情页地址-生产
     */
    private final String PATIENT_HEALTH_DETAIL_OL = "https://laputa.jd.com/healthRecords/recordsInfo/basicInformation?tenantUnid=8888_3_hy-patient_5_aAYUUe&patientId=";

    /**
     * 档案列表页地址-预发
     */
    private final String PATIENT_HEALTH_LIST_YF = "https://laputa-yf.jd.com/healthRecords/recordsInfo/recordList?tenantUnid=8888_3_hy-patient_5_aAYUUe&diagId=";

    /**
     * 档案列表页地址-生产
     */
    private final String PATIENT_HEALTH_LIST_OL = "https://laputa.jd.com/healthRecords/recordsInfo/recordList?tenantUnid=8888_3_hy-patient_5_aAYUUe&diagId=";

    /**
     * 新增档案页地址-预发
     */
    private final String CREATE_PATIENT_HEALTH_YF = "https://laputa-yf.jd.com/healthRecords/recordsInfo/simpleCreate?tenantUnid=8888_3_hy-patient_5_aAYUUe&diagId=";

    /**
     * 新增档案页地址-生产
     */
    private final String CREATE_PATIENT_HEALTH_OL = "https://laputa.jd.com/healthRecords/recordsInfo/simpleCreate?tenantUnid=8888_3_hy-patient_5_aAYUUe&diagId=";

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
        JSONObject init = new JSONObject();
        init.put("button_10053_jumpUrl", this.getJumpUrl(diagInfo, contextParam));
        return init;
    }

    private String getJumpUrl(DiagInfoDTO diagInfo, JSONObject contextParam){
        String url = envUtil.isYfb() ? CREATE_PATIENT_HEALTH_YF + diagInfo.getPlatformDiagId() : CREATE_PATIENT_HEALTH_OL + diagInfo.getPlatformDiagId();;
        Boolean havePatientInfo = contextParam.getBoolean(PageSupportConstant.CONTEXT_PARAM_HAVE_PATIENT_INFO);
        if(havePatientInfo != null && havePatientInfo){
            if(diagInfo.getPatientId() != null){
                url = envUtil.isYfb() ? PATIENT_HEALTH_DETAIL_YF + diagInfo.getPatientId() : PATIENT_HEALTH_DETAIL_OL + diagInfo.getPatientId();
            } else {
                url = envUtil.isYfb() ? PATIENT_HEALTH_LIST_YF + diagInfo.getPlatformDiagId() : PATIENT_HEALTH_LIST_OL + diagInfo.getPlatformDiagId();
            }
        }
        return url;
    }
}
