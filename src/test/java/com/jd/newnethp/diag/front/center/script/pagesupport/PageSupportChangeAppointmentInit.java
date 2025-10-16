package com.jd.newnethp.diag.front.center.script.pagesupport;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.enums.DiagChangeNumEnum;
import com.jd.newnethp.trade.center.export.core.param.DiagChangeNumParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

public class PageSupportChangeAppointmentInit extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private VegaService vegaService;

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
        if(!Objects.equals(diagInfo.getDiagType(), 30000) && !Objects.equals(diagInfo.getDiagType(), 20000)){
            return null;
        }
        String businessGraySign = diagInfo.getInnerBusinessDataInfo().getBusinessGraySign();
        if(StringUtil.isBlank(businessGraySign) || businessGraySign.length() < 2 || !Objects.equals(businessGraySign.substring(businessGraySign.length()-2, businessGraySign.length()-1), "1")){
            //因为电话问诊修改预约时间进行了整体改造，所有只有新单才走新逻辑，所以当非新单时直接返回空，businessGraySign倒数第二位是1表明为新单
            return null;
        }
        DiagChangeNumParam diagChangeNumParam = new DiagChangeNumParam();
        diagChangeNumParam.setUserPin(param.getString("userPin"));
        diagChangeNumParam.setDiagId(diagInfo.getPlatformDiagId());
        diagChangeNumParam.setType(DiagChangeNumEnum.PATIENT_CHANGE_APPOINTMENT.getType());
        JSONObject parmMap = JsonUtil.parseObject(JsonUtil.toJSONString(diagChangeNumParam));
        parmMap.put("pin", param.get("userPin").toString());
        //获取可以修改预约时间次数
        Object executeScript = vegaService.executeScript("FrontFassQueryResidueTimes", parmMap);
        Integer residueTimesResult = 0;
        if(executeScript != null) {
            JSONObject queryResidueTimesResult = JsonUtil.parseObject(JsonUtil.toJSONString(executeScript));
            residueTimesResult = queryResidueTimesResult.getInteger("residueTimes") != null ? queryResidueTimesResult.getInteger("residueTimes") : 0;
        }
        JSONObject init = new JSONObject();
        init.put("patientChangeAppointmentStatus", residueTimesResult > 0);
        return init;
    }
}
