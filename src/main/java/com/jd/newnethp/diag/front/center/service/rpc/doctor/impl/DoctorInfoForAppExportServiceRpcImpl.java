package com.jd.newnethp.diag.front.center.service.rpc.doctor.impl;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorInfoForAppExportServiceRpc;
import com.jd.pop.nethp.base.export.JsfResult;
import com.jd.pop.nethp.base.export.dto.DoctorInfoDetailDTO;
import com.jd.pop.nethp.base.export.param.DoctorDetailParam;
import com.jd.pop.nethp.base.export.service.DoctorInfoForAppExportService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/6/28 15:49
 */
@Service
public class DoctorInfoForAppExportServiceRpcImpl implements DoctorInfoForAppExportServiceRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private DoctorInfoForAppExportService doctorInfoForAppExportService;
    @Override
    @JProfiler(jKey = "rpc.doctor.DoctorInfoForAppExportServiceRpcImpl.queryDoctorDetail", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorInfoDetailDTO queryDoctorDetail(DoctorDetailParam doctorDetailParam) {
        logger.info("DoctorInfoForAppExportServiceRpcImpl-->queryDoctorDetail doctorDetailParam:{}", JsonUtil.toJSONString(doctorDetailParam));
        JsfResult<DoctorInfoDetailDTO> result = doctorInfoForAppExportService.queryDoctorDetail(doctorDetailParam);
        logger.info("DoctorInfoForAppExportServiceRpcImpl-->queryDoctorDetail result:{}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
            return result.getData();
        }
        return null;
    }
}
