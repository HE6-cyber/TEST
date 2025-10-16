package com.jd.newnethp.diag.front.center.service.doctor.base.impl;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.doctor.base.HospitalBaseInfoService;
import com.jd.pop.nethp.base.export.JsfResult;
import com.jd.pop.nethp.base.export.dto.HospitalDTO;
import com.jd.pop.nethp.base.export.service.BaseInfoForAppExportService;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 医生端医院基础数据service
 *
 * @author madekai
 * @date 2019-12-14 18:40
 */
@Service("doctorHospitalBaseInfoService")
public class HospitalBaseInfoServiceImpl implements HospitalBaseInfoService {

    private Logger logger = LogUtil.getLogger(getClass());

    @Resource
    private BaseInfoForAppExportService baseInfoForAppExportService;

    @Override
    public List<HospitalDTO> queryHospitalByName(String hospitalName) {
        logger.info("HospitalBaseInfoServiceImpl-->queryHospitalByName hospitalName={}", hospitalName);
        JsfResult<List<HospitalDTO>> rpcResult = baseInfoForAppExportService.queryHospitalByName(hospitalName);
        logger.info("HospitalBaseInfoServiceImpl-->queryHospitalByName rpcResult={}", JsonUtil.toJSONStringWithDateFormat(rpcResult));
        if (null != rpcResult && rpcResult.getCode().equals(BusinessErrorCode.SUCCESS.getCode())) {
            return rpcResult.getData();
        }
        return null;
    }
}
