package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * 诊后查询医生信息
 * @author zhangkai317
 * @2023年07月17日
 */
@Component
public class PreDiagDoctorBaseInfoInit  extends AbstractPreDiagGuideCodeInitComponent{


    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_DOCTOR_BASE_INFO;
    }

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        Object doctorId = preDiagGuideBaseParam.findParamVal("doctorId",Object.class);
        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
        if(Objects.isNull(doctorId)){
            return null;
        }
        String tenantType = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.CONTEXT_PARAM_TENANT_TYPE, String.class);
        if(StringUtil.isBlank(tenantType)){
            tenantType = "JD8888";
        }
        doctorDetailClientParam.setDoctorId(Long.valueOf(String.valueOf(doctorId)));
        doctorDetailClientParam.setTenantId(tenantType);
        DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfo(doctorDetailClientParam);
        if(Objects.isNull(doctorBaseInfoClientDTO)){
            return null;
        }
        ConcurrentMap<String, Object> contextMap = Maps.newConcurrentMap();
        contextMap.put(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_BASE_INFO, doctorBaseInfoClientDTO);
        return contextMap;
    }

}
