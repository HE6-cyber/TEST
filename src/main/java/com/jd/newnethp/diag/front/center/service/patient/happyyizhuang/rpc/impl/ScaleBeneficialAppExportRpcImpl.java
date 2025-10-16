package com.jd.newnethp.diag.front.center.service.patient.happyyizhuang.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.survey.plan.center.export.app.ScaleBeneficialAppExportService;
import com.jd.nethp.survey.plan.center.export.dto.ScaleAnswerInfoDTO;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.patient.happyyizhuang.rpc.ScaleBeneficialAppExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.enums.BusinessSceneEnum;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**查询幸福亦庄
 * 心理健康量表列表
 *
 */
@Service
public class ScaleBeneficialAppExportRpcImpl implements ScaleBeneficialAppExportRpc {
    /** logger */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**导入rpc依赖 */
    @Autowired
    private ScaleBeneficialAppExportService appExportService;


    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.happyyizhuang.rpc.impl.ScaleBeneficialAppExportRpcImpl.queryStaffScaleList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<ScaleAnswerInfoDTO> queryStaffScaleList(Long beneficialId, String userPin) {
        logger.info("ScaleBeneficialAppExportRpcImpl-->queryStaffScaleList before rcp call|beneficialId={},userPin={}",beneficialId,userPin);
        List<ScaleAnswerInfoDTO> result = null ;
        // 直接远程rpc调用外部服务实现
        result = appExportService.queryHappyYiZhuangStaffScaleList(beneficialId, userPin);
        logger.info("ScaleBeneficialAppExportRpcImpl-->queryStaffScaleList after rcp call| scaleAnswerInfoDTOS={}", JsonUtil.toJSONString(result));
        if (result != null && result.size()>0){
            return result;
        }
       throw BusinessException.asBusinessException(AppBusinessErrorCode.HAVE_NO_DATA);

    }


    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.happyyizhuang.rpc.impl.ScaleBeneficialAppExportRpcImpl.queryFamilyScaleList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<ScaleAnswerInfoDTO> queryFamilyScaleList(Long beneficialId, String userPin) {
        logger.info("ScaleBeneficialAppExportRpcImpl-->queryFamilyScaleList before rcp call|beneficialId={},userPin={}",beneficialId,userPin);
        // 初始默认返回值
        List<ScaleAnswerInfoDTO> result = null ;
        // 直接远程rpc调用外部服务实现
        result =  appExportService.queryHappyYiZhuangFamilyScaleList(beneficialId, userPin);
        logger.info("ScaleBeneficialAppExportRpcImpl-->queryFamilyScaleList after rcp call| stopDiagStatus={}", JsonUtil.toJSONString(result));
        if (result != null && result.size()>0){
            return result;
        }
        throw BusinessException.asBusinessException(AppBusinessErrorCode.HAVE_NO_DATA);
    }
}
