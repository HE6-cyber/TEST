package com.jd.newnethp.diag.front.center.service.patient.base.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.model.center.export.domain.DoctorRecommendRankDTO;
import com.jd.nethp.model.center.export.service.DoctorRecommendExport;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpEndPointConstant;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorRecommendExportRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 垂搜推荐医生
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class DoctorRecommendExportRpcImpl implements DoctorRecommendExportRpc {

    @Autowired
    private DoctorRecommendExport doctorRecommendExport;

    @Override
    @JProfiler(jKey = "newnethpfront.rpc.DoctorRecommendExport.doctorRecommend", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DoctorRecommendRankDTO> doctorRecommend(String sceneCode, Map paramJson) {
        log.info("DoctorRecommendExportRpcImpl->doctorRecommend->sceneCode={}, paramJson={}", sceneCode, JsonUtil.toJSONString(paramJson));
        CallerInfo callerInfo = null;
        try {
            if (StringUtil.isEmpty(sceneCode)) {
                return null;
            }
            callerInfo = UmpUtil.getInstance().start(UmpEndPointConstant.SEARCH_RECOMMEND_DOCTOR_LIST_UMP_PREFIX+sceneCode);
            Result<List<DoctorRecommendRankDTO>> jsfResult = doctorRecommendExport.doctorRecommend(sceneCode, paramJson);
            log.info("DoctorRecommendExportRpcImpl->doctorRecommend->sceneCode={}, jsfResult={}", sceneCode, JsonUtil.toJSONString(jsfResult));
            if (Objects.nonNull(jsfResult) && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                return jsfResult.getData();
            }
        } catch (Exception e) {
            log.error("DoctorRecommendExportRpcImpl->doctorRecommend->error=", e);
            UmpUtil.getInstance().error(callerInfo);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMP_CUSTOM_RCOMMEND_DOCTOR_ERROR, String.format("推荐医生异常!!，logId=%s，sceneCode=%s，paramJson=%s", MDC.get(SystemConstant.RX_LOGID), sceneCode, paramJson));
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call doctorRecommendExport.doctorRecommend exception"+e.getMessage());
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }
}
