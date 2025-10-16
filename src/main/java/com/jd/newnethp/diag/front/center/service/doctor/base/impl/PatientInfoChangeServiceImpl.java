package com.jd.newnethp.diag.front.center.service.doctor.base.impl;

import com.google.common.collect.Sets;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.export.message.dto.PatientInfoChangeParam;
import com.jd.newnethp.diag.front.center.service.doctor.base.PatientInfoChangeService;
import com.jd.newnethp.diag.front.center.service.rpc.review.OfflineMedicalOperateExportRpc;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Set;


/**
 * @author zhangzengke
 * @description 患者信息变更处理逻辑
 * @date 2022/4/27
 */
@Slf4j
@Service("updateOfflineRecordsService")
public class PatientInfoChangeServiceImpl implements PatientInfoChangeService {

    @Autowired
    private OfflineMedicalOperateExportRpc offlineMedicalOperateExportRpc;

    public static final Set<String> NEED_TO_DEAL_FIELDS = Sets.newHashSet("patient_name",
            "relation","sex","birthday","cert_type","cert_minor_type","cert_num","phone");

    @Override
    public Boolean doBusiness(PatientInfoChangeParam param) {
        log.info("PatientInfoChangeServiceImpl doBusiness start param={}", JsonUtil.toJSONString(param));

        if (param.getPatientId() == null){
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        boolean hasNeedDealField = Boolean.FALSE;
        for (String remark : param.getRemark()) {
            if (NEED_TO_DEAL_FIELDS.contains(remark)) {
                hasNeedDealField = Boolean.TRUE;
                break;
            }
        }
        if (!hasNeedDealField){
            log.info("PatientInfoChangeServiceImpl doBusiness 变更的字段不需要关注 param={}", JsonUtil.toJSONString(param));
            return Boolean.TRUE;
        }

        return offlineMedicalOperateExportRpc.updateOfflineRecordsByPatientId(param);
    }
}
