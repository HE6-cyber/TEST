package com.jd.newnethp.diag.front.center.service.vega.script;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import groovy.lang.Binding;
import org.slf4j.MDC;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Objects;

/**
 * @author lijingyi30
 * @date 2023-07-11 20:56
 */
public class GetProtocolBySkuIdScript extends SingletonScript {
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;
    @Override
    public Object run(Binding binding){
        JSONObject paramObj = (JSONObject) binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            logger.error("GetProtocolBySkuIdScript paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Map requestParam = (Map)paramObj;
        JSONObject jsonObject = (JSONObject) requestParam.get("jsonObject");
        if(Objects.isNull(jsonObject)){
            logger.error("GetProtocolBySkuIdScript diagInfo is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if(Objects.nonNull(jsonObject.getString("skuId"))){
            //把前端传入的String类型的skuId转成Long类型
            Long skuId = Long.valueOf(jsonObject.getString("skuId"));
            DoctorServiceQueryClientParam doctorServiceQueryClientParam = new DoctorServiceQueryClientParam();
            doctorServiceQueryClientParam.setSkuId(skuId);
            DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = doctorSearchRpc.queryDoctorInfoBySkuId(doctorServiceQueryClientParam);
            if(Objects.isNull(doctorInfoDetailClientDTO)){
                Profiler.businessAlarm(UmpCustomKeyConstant.MUTI_DOCTOR_LIST_AND_PAGE,
                        String.format("skuId查找租户异常, logId=%s, traceId=%s", MDC.get(SystemConstant.RX_LOGID), MDC.get(SystemConstant.NHP_TRACE_LOGID)));
            }
            if(Objects.nonNull(doctorInfoDetailClientDTO)) {
                String tenantId = doctorInfoDetailClientDTO.getTenantId();
                jsonObject.put("tenantId",tenantId);
            }
        }
        return null;
    }
}
