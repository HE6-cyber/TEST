package com.jd.newnethp.diag.front.center.service.rpc.doctor.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.data.extract.export.DoctorIndexQueryExport;
import com.jd.nethp.data.extract.export.dto.DoctorSortScoreDTO;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorIndexQueryExportRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Objects;

/**
 * @Description:
 * @Author:liuliangliang1
 * @date:2022/9/21 19:43
 */
@Service
public class DoctorIndexQueryExportRpcImpl implements DoctorIndexQueryExportRpc {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private DoctorIndexQueryExport doctorIndexQueryExport;

    @Override
    @JProfiler(jKey = "front-center.DoctorIndexQueryExportRpcImpl.queryCommonDoctorIndex", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DoctorSortScoreDTO> queryCommonDoctorIndex(Long doctorId, Integer scoreType) {
        logger.info("DoctorIndexQueryExportRpcImpl-->queryCommonDoctorIndex doctorId:{},scoreType:{}",doctorId,scoreType);
        HashMap<String, Object> param = new HashMap<>();
        param.put("doctorId",doctorId);
        param.put("scoreType",scoreType);
        JsfResult<List<DoctorSortScoreDTO>> listJsfResult = doctorIndexQueryExport.queryCommonDoctorIndex(param);
        logger.info("DoctorIndexQueryExportRpcImpl-->queryCommonDoctorIndex listJsfResult:{}", JsonUtil.toJSONString(listJsfResult));
        if (listJsfResult.isSuccess() && !Objects.isNull(listJsfResult.getData())){
            return listJsfResult.getData();
        }
        return null;
    }
}
