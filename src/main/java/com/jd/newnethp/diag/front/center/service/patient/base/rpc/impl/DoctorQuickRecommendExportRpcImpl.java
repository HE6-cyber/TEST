package com.jd.newnethp.diag.front.center.service.patient.base.rpc.impl;

import com.alibaba.fastjson.JSONArray;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.model.center.export.service.DoctorQuickRecommendExport;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpEndPointConstant;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorQuickRecommendExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.homepage.domain.DoctorQuickRecommend;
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
 * 快筛推荐医生
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class DoctorQuickRecommendExportRpcImpl implements DoctorQuickRecommendExportRpc {

    @Autowired
    private DoctorQuickRecommendExport doctorQuickRecommendExport;

    @Override
    @JProfiler(jKey = "newnethpfront.rpc.DoctorQuickRecommendExport.doctorQuickRecommend", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DoctorQuickRecommend> doctorQuickRecommend(String sceneCode, Map paramJson) {
        log.info("DoctorQuickRecommendExportRpcImpl->doctorQuickRecommend->sceneCode={}, paramJson={}", sceneCode, JsonUtil.toJSONString(paramJson));
        CallerInfo callerInfo = null;
        try {
            if (StringUtil.isEmpty(sceneCode)) {
                return null;
            }
            callerInfo = UmpUtil.getInstance().start(UmpEndPointConstant.QUICK_RECOMMEND_DOCTOR_LIST_UMP_PREFIX+sceneCode);
            Result<List<Map<String, Object>>> jsfResult = doctorQuickRecommendExport.doctorQuickRecommend(sceneCode, paramJson);
            log.info("DoctorQuickRecommendExportRpcImpl->doctorQuickRecommend->sceneCode={}, jsfResult={}", sceneCode, JsonUtil.toJSONString(jsfResult));
            if (Objects.nonNull(jsfResult) && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && Objects.nonNull(jsfResult.getData())) {
                return JSONArray.parseArray(JsonUtil.toJSONString(jsfResult.getData()), DoctorQuickRecommend.class);
            }
        } catch (Exception e) {
            log.error("DoctorQuickRecommendExportRpcImpl->doctorQuickRecommend->error=", e);
            UmpUtil.getInstance().error(callerInfo);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMP_CUSTOM_RCOMMEND_DOCTOR_ERROR, String.format("推荐医生异常!!，logId=%s，sceneCode=%s，paramJson=%s", MDC.get(SystemConstant.RX_LOGID), sceneCode, paramJson));
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call doctorQuickRecommendExport.doctorQuickRecommend exception"+e.getMessage());
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }
}
