package com.jd.newnethp.diag.front.center.script.pagesupport;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.doctor.monitor.server.export.dto.ActiveDoctorStatisticDTO;
import com.jd.nethp.doctor.monitor.server.export.service.ActiveDoctorExport;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

public class PageSupportAciveDoctorStatisticalInit extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());


    @Autowired
    private ActiveDoctorExport activeDoctorExport;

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
        if(diagInfo == null){
            return null;
        }
        Long doctorId = diagInfo.getReceptionDoctorId() != null ? diagInfo.getReceptionDoctorId() : diagInfo.getDoctorId();
        logger.info("PageSupportAciveDoctorStatisticalInit->run,doctorId={}", doctorId);
        Result<ActiveDoctorStatisticDTO> result = activeDoctorExport.getActiveDoctorStatisticalDTOByDocId(doctorId);
        logger.info("PageSupportAciveDoctorStatisticalInit->run,result={}", JsonUtil.toJSONStringWithDateFormat(result));
        if(result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null){
            JSONObject init = new JSONObject();
            init.put("activeDoctorStatisticDTO", result.getData());
            return init;
        }
        return null;
    }
}
