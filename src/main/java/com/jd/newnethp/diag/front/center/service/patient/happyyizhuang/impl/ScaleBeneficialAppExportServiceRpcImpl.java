package com.jd.newnethp.diag.front.center.service.patient.happyyizhuang.impl;

import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.nethp.survey.plan.center.export.dto.ScaleAnswerInfoDTO;
import com.jd.newnethp.diag.front.center.common.enums.HappyYiZhuangEnum;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.patient.happyyizhuang.ScaleBeneficialAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.happyyizhuang.rpc.ScaleBeneficialAppExportRpc;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ScaleBeneficialAppExportServiceRpcImpl implements ScaleBeneficialAppExportServiceRpc {
    /** 量表权益接口*/
    @Autowired
    private ScaleBeneficialAppExportRpc scaleBeneficialAppExportRpc;
    /** 日志 */
    private Logger logger = LogUtil.getLogger(getClass());

    /**
     *
     * @param beneficialId
     * @param userPin
     * @param flag  1: 员工 2：家属
     * @return
     */
    @Override
    public List<ScaleAnswerInfoDTO> queryHappyYiZhuangScaleList(Long beneficialId, String userPin, Integer flag) {
        logger.info("ScaleBeneficialAppExportServiceRpcImpl-->queryHappyYiZhuangScaleList ，beneficialId={},userPin={},flag={}",beneficialId,userPin,flag);
        if(HappyYiZhuangEnum.STAFF.getCode().equals(flag)){
            return scaleBeneficialAppExportRpc.queryStaffScaleList(beneficialId, userPin);
        }else if (HappyYiZhuangEnum.FAMILY.getCode().equals(flag)){
            return scaleBeneficialAppExportRpc.queryFamilyScaleList(beneficialId, userPin);
        }else {
            logger.error("ScaleBeneficialAppExportServiceRpcImpl-->queryHappyYiZhuangScaleList 参数异常，flag={}",flag);
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
    }
}
