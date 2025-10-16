package com.jd.newnethp.diag.front.center.service.patient.activity.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.inventory.export.dto.DeductionActivityDTO;
import com.jd.medicine.inventory.export.dto.FictitiousActivityDTO;
import com.jd.medicine.inventory.export.service.activity.man.ActivityManageExportService;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.ActivityManageExportServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 创建用户活动rpc服务
 *
 * @author liuxiaoye9
 * @date 2024-09-10 16:53
 */
@Service
public class ActivityManageExportServiceRpcImpl implements ActivityManageExportServiceRpc {

    private Logger logger = LogUtil.getLogger(getClass());

    /**
     * 活动系统的创建服务
     */
    @Autowired
    private ActivityManageExportService activityManageExportService;

    /**
     * 执行活动
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.ActivityManageExportServiceRpcImpl.createActivity", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean createActivity(DeductionActivityDTO deductionActivityDTO) {
        logger.info("ActivityManageExportServiceRpcImpl-->createActivity rpc deductionActivityDTO={}", JsonUtil.toJSONString(deductionActivityDTO));
        try {
            JsfResult<Boolean> result = activityManageExportService.createActivity(deductionActivityDTO, null);
            logger.info("ActivityManageExportServiceRpcImpl-->createActivity rpc result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("ActivityManageExportServiceRpcImpl-->createActivity rpc,error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call ActivityManageExportServiceRpcImpl.createActivity exception");
        }
        return null;
    }

    /**
     * 执行活动
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.ActivityManageExportServiceRpcImpl.queryActivityDetailByActivityTypeId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<FictitiousActivityDTO> queryActivityDetailByActivityTypeId(DeductionActivityDTO deductionActivityDTO) {
        logger.info("ActivityManageExportServiceRpcImpl-->queryActivityDetailByActivityTypeId rpc deductionActivityDTO={}", JsonUtil.toJSONString(deductionActivityDTO));
        try {
            JsfResult<List<FictitiousActivityDTO>> result = activityManageExportService.queryActivityDetailByActivityTypeId(deductionActivityDTO);
            logger.info("ActivityManageExportServiceRpcImpl-->queryActivityDetailByActivityTypeId rpc result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("ActivityManageExportServiceRpcImpl-->queryActivityDetailByActivityTypeId rpc,error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call ActivityManageExportServiceRpcImpl.queryActivityDetailByActivityTypeId exception");
        }
        return null;
    }

}
