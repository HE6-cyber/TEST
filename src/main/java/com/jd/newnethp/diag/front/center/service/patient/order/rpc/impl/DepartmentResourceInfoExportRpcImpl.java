package com.jd.newnethp.diag.front.center.service.patient.order.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.DepartmentResourceInfoExportRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.triage.export.department.DepartmentResourceInfoExport;
import com.jdh.nethp.triage.export.dto.PatientDrugInfoDepartmentDto;
import com.jdh.nethp.triage.export.param.PatientAndDrugsParam;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 科室资源处理
 *
 * @author yinqikuo
 * @date 2021-01-14 20:16
 */
@Service
public class DepartmentResourceInfoExportRpcImpl implements DepartmentResourceInfoExportRpc {

    /**
     * logger
     */
    private Logger logger = LogUtil.getLogger(getClass());

    /**
     * 科室资源处理
     */
    @Autowired
    private DepartmentResourceInfoExport departmentResourceInfoExport;

    /**
     * 根据患者药品信息查询对应科室
     *
     * @param patientAndDrugsParam
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.order.rpc.impl.DepartmentResourceInfoExportRpcImpl.queryDepartmentByPatientDrugInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public PatientDrugInfoDepartmentDto queryDepartmentByPatientDrugInfo(PatientAndDrugsParam patientAndDrugsParam) {
        logger.info("DepartmentResourceInfoExportRpcImpl-->queryDepartmentByPatientDrugInfo, patientAndDrugsParam={}", JsonUtil.toJSONString(patientAndDrugsParam));
        RxClientDTO rxClientDTO = RxClientUtil.getRxClientDTO("com.jd.newnethp.diag.front.center.service.patient.order.rpc.impl.DepartmentResourceInfoExportRpcImpl.queryDepartmentByPatientDrugInfo");
        Result<PatientDrugInfoDepartmentDto> result = departmentResourceInfoExport.queryDepartmentByPatientDrugInfo(rxClientDTO, patientAndDrugsParam);
        logger.info("DepartmentResourceInfoExportRpcImpl-->queryDepartmentByPatientDrugInfo, result={}", JsonUtil.toJSONString(result));

        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }

        return null;
    }
}
