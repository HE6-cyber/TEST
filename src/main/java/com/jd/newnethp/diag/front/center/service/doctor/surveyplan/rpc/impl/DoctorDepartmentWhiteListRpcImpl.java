package com.jd.newnethp.diag.front.center.service.doctor.surveyplan.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.survey.plan.center.export.dto.WhiteListResultDTO;
import com.jd.nethp.survey.plan.center.export.tool.app.DoctorDepartmentWhiteListExportService;
import com.jd.newnethp.diag.front.center.service.doctor.surveyplan.rpc.DoctorDepartmentWhiteListRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class DoctorDepartmentWhiteListRpcImpl implements DoctorDepartmentWhiteListRpc {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 医生端-随访计划-查询是否支持科室接口
     */
    @Autowired
    private DoctorDepartmentWhiteListExportService doctorDepartmentWhiteListExportService;

    /**
     * 查询科室是否在科室白名单中（随访计划、量表、问诊表专用）
     *
     * @param firstDepartmentId
     * @param secondDepartmentId
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorDepartmentWhiteListRpcImpl.queryIsInWhilteListWithPlanScaleInquiry", mState = {JProEnum.TP, JProEnum.FunctionError})
    public WhiteListResultDTO queryIsInWhilteList(Long firstDepartmentId, Long secondDepartmentId) {
        logger.info("DoctorDepartmentWhiteListRpcImpl-->queryIsInWhilteListWithPlanScaleInquiry before rcp call| firstDepartmentId={},secondDepartmentId={}",
                firstDepartmentId, secondDepartmentId);
        WhiteListResultDTO result = null;
        if (secondDepartmentId == null) {
            return result;
        }
        JsfResult<WhiteListResultDTO> jsfResult = doctorDepartmentWhiteListExportService.queryIsInWhilteList(firstDepartmentId, secondDepartmentId);
        logger.info("DoctorDepartmentWhiteListRpcImpl-->queryIsInWhilteListWithPlanScaleInquiry after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
            result = jsfResult.getData();
        }
        return result;
    }

    /**
     * 查询科室是否在科室白名单中（随访计划、量表、问诊表专用）
     *
     * @param firstDepartmentId
     * @param secondDepartmentId
     * @param doctorPin
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorDepartmentWhiteListRpcImpl.queryIsInWhiteListWithPlanScaleInquiry", mState = {JProEnum.TP, JProEnum.FunctionError})
    public WhiteListResultDTO queryIsInWhiteList(Long firstDepartmentId, Long secondDepartmentId, String doctorPin) {
        logger.info("DoctorDepartmentWhiteListRpcImpl-->queryIsInWhiteListWithPlanScaleInquiry before rcp call| firstDepartmentId={},secondDepartmentId={},doctorPin={}",
                firstDepartmentId, secondDepartmentId,doctorPin);
        WhiteListResultDTO result = null;
        if (secondDepartmentId == null) {
            return null;
        }
        JsfResult<WhiteListResultDTO> jsfResult = doctorDepartmentWhiteListExportService.queryIsInWhiteList(firstDepartmentId, secondDepartmentId,doctorPin);
        logger.info("DoctorDepartmentWhiteListRpcImpl-->queryIsInWhiteListWithPlanScaleInquiry after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
            result = jsfResult.getData();
        }
        return result;
    }

}
