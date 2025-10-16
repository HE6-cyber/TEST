package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.initparam;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.export.triage.dto.AssignControlDetailQueryResDTO;
import com.jd.newnethp.diag.export.triage.dto.AssignControlQueryDTO;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorServicePackageRpc;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagInitParam;
import com.jd.newnethp.diag.front.center.service.rpc.triage.AssignControlExportRpc;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.doctor.base.client.param.ProfessionInfoQueryParam;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * 查询医生基本信息
 * @author zhangkai317
 * @data 2021年07月02日
 */
@Component("proDiagDoctorBaseInfoInit")
public class ProDiagDoctorBaseInfoInitImpl implements ProDiagInitParam {
    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Resource
    private DoctorServicePackageRpc doctorServicePackageRpc;

    @Override
    public void initParam(ProDiagGuideContext proDiagGuideContext) {
        Object doctorId = proDiagGuideContext.getParamMap().get("doctorId");
        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
        if(Objects.isNull(doctorId)){
            return;
        }
        doctorDetailClientParam.setDoctorId(Long.valueOf(String.valueOf(doctorId)));
        doctorDetailClientParam.setTenantId("JD8888");
        DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfo(doctorDetailClientParam);
        if(Objects.isNull(doctorBaseInfoClientDTO)){
            return;
        }
        proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_DOCTOR_BASE_INFO, doctorBaseInfoClientDTO);
    }
}
