package com.jd.newnethp.diag.front.center.service.doctor.evaluation.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.basedata.evaluate.gw.export.dto.DoctorEvaluationDTO;
import com.jd.medicine.basedata.evaluate.gw.export.service.GwDoctorEvaluationExportService;
import com.jd.newnethp.diag.front.center.service.doctor.evaluation.EvaluationService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @Author zhangqi1011
 * @Date 2022/8/24 14:10
 * @PackageName:com.jd.newnethp.diag.front.center.service.doctor.evaluation.impl
 * @ClassName: EvaluationServiceImpl
 * @Description:
 * @Version 1.0
 */
@Service
public class EvaluationServiceImpl implements EvaluationService {

    /**
     * logger 日志
     */
    private static final Logger logger = LoggerFactory.getLogger(EvaluationServiceImpl.class);

    /**
     * 新评价系统相关接口
     */
    @Resource
    private GwDoctorEvaluationExportService gwDoctorEvaluationExportService;


    /**
     * NHPPCoreDoctorEvaluation/getEvaluationByDiagOrderIdAndPin
     * 患者查看指定订单的评价详情
     *
     * @param orderId
     * @param pin
     * @return DoctorEvaluationDTO
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.patient.center.service.core.doctor.impl.EvaluationServiceImpl.getEvaluationByDiagOrderIdAndPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorEvaluationDTO getEvaluationByDiagOrderIdAndPin(Long orderId, String pin) {
        DoctorEvaluationDTO res = null;
        logger.info("EvaluationServiceImpl->getEvaluationByDiagOrderIdAndPin.before,orderId:{},pin={}",
                orderId,pin);

        JsfResult<DoctorEvaluationDTO> result = gwDoctorEvaluationExportService.getEvaluationByDiagOrderIdAndPin(orderId, pin);
        logger.info("EvaluationServiceImpl->getEvaluationByDiagOrderIdAndPin.after,orderId:{},pin={},result:{}",
                orderId, pin, JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())){
            res = result.getData();
        }
        logger.info("EvaluationServiceImpl->getEvaluationByDiagOrderIdAndPin.return,result:{}",
                JsonUtil.toJSONString(res));
        return res;
    }
}
