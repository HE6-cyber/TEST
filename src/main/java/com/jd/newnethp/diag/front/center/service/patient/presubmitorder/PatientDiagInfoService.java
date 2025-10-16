package com.jd.newnethp.diag.front.center.service.patient.presubmitorder;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.jd.newnethp.diag.front.center.export.dto.DiagDiseaseDescDTO;
import com.jd.newnethp.trade.center.identify.export.param.DelInquiryHisParam;
import com.jd.newnethp.trade.center.identify.export.param.QueryPatientDiagParam;

import java.util.List;

/** 预问诊获取历史问诊单信息
 * @Description:
 * @Author liliting1
 * @Date 2022/10/24 11:26 下午
 */
public interface PatientDiagInfoService {

    /**
     * @param queryPatientDiagParam
     * @return
     */
    List<DiagDiseaseDescDTO> queryDiagDiseaseDescList(QueryPatientDiagParam queryPatientDiagParam);

    /**
     * 删除历史问诊疾病描述
     * @return
     */
    Boolean deleteHistoryDiagDiseaseDesc(DelInquiryHisParam param);

}