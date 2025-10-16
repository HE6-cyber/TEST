package com.jd.newnethp.diag.front.center.service.doctor.evaluation;

import com.jd.medicine.basedata.evaluate.gw.export.dto.DoctorEvaluationDTO;

/**
 * @Author zhangqi1011
 * @Date 2022/8/24 14:09
 * @PackageName:com.jd.newnethp.diag.front.center.service.doctor.evaluation
 * @ClassName: EvaluationService
 * @Description: 评价服务
 * @Version 1.0
 */
public interface EvaluationService {

    /**
     * NHPPCoreDoctorEvaluation/getEvaluationByDiagOrderIdAndPin
     * 患者查看指定订单的评价详情
     * @param orderId
     * @param pin
     * @return DoctorEvaluationDTO
     */
    DoctorEvaluationDTO getEvaluationByDiagOrderIdAndPin(Long orderId, String pin);
}
