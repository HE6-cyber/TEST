package com.jd.newnethp.diag.front.center.service.patient.order.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.SupporterResourceInfoExportRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.triage.export.dto.PatientDrugInfoDepartmentDto;
import com.jdh.nethp.triage.export.param.SupporterResourceUsageParam;
import com.jdh.nethp.triage.export.supporter.SupporterResourceInfoExport;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 服务提供者资源处理
 *
 * @author yinqikuo
 * @date 2021-01-14 20:15
 */
@Service
public class SupporterResourceInfoExportRpcImpl implements SupporterResourceInfoExportRpc {

    /**
     * logger
     */
    private Logger logger = LogUtil.getLogger(getClass());

    /**
     * 服务提供者资源处理
     */
    @Autowired
    private SupporterResourceInfoExport supporterResourceInfoExport;

    /**
     * 查询部门下医生是否可进行服务
     *
     * @param supporterResourceUsageParam
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.order.rpc.impl.SupporterResourceInfoExportRpcImpl.getSupporterResourceUsageByDepartment", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean getSupporterResourceUsageByDepartment(SupporterResourceUsageParam supporterResourceUsageParam) {
        logger.info("SupporterResourceInfoExportRpcImpl-->queryDepartmentByPatientDrugInfo, supporterResourceUsageParam={}", JsonUtil.toJSONString(supporterResourceUsageParam));
        RxClientDTO rxClientDTO = RxClientUtil.getRxClientDTO("com.jd.newnethp.diag.front.center.service.patient.order.rpc.impl.SupporterResourceInfoExportRpcImpl.getSupporterResourceUsageByDepartment");
        Result<Boolean> result = supporterResourceInfoExport.getSupporterResourceUsageByDepartment(rxClientDTO, supporterResourceUsageParam);
        logger.info("SupporterResourceInfoExportRpcImpl-->queryDepartmentByPatientDrugInfo, result={}", JsonUtil.toJSONString(result));

        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }

        return Boolean.FALSE;
    }
}
