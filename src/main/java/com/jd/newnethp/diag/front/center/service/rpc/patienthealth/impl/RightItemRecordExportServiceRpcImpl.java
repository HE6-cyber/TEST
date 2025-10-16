package com.jd.newnethp.diag.front.center.service.rpc.patienthealth.impl;

import com.jd.health.management.platform.employee.export.dto.EmployeeRightItemRpcDTO;
import com.jd.health.management.platform.employee.export.dto.RightItemCarryGroupUrlDTO;
import com.jd.health.management.platform.employee.export.dto.RightItemRecordDTO;
import com.jd.health.management.platform.employee.export.param.RightItemQueryParam;
import com.jd.health.management.platform.employee.export.param.RightItemRecordQueryParam;
import com.jd.health.management.platform.employee.export.service.RightItemRecordExportService;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.RightItemRecordExportServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 描述
 *
 * @author liushang16
 * @description 描述
 * @date 2022/9/8 21:12
 */
@Service
public class RightItemRecordExportServiceRpcImpl implements RightItemRecordExportServiceRpc {

    /**
     * 日志工具类
     */
    private final Logger logger = LogUtil.getLogger(this.getClass());

    /**
     * 健管权益服务类
     */
    @Autowired
    private RightItemRecordExportService rightItemRecordExportService;


    @Override
    public List<EmployeeRightItemRpcDTO> getRightItems(String userPin, Long servicePackageId) {

        try {
            logger.info("RightItemRecordExportServiceRpcImpl-->getRightItems userPin={},servicePackageId={}", userPin, servicePackageId);
            JsfResult<List<EmployeeRightItemRpcDTO>> rightItems = rightItemRecordExportService.getRightItems(userPin, servicePackageId);
            logger.info("RightItemRecordExportServiceRpcImpl-->getRightItems rightItems={}", JsonUtil.toJSONString(rightItems));
            if (rightItems != null && BusinessErrorCode.SUCCESS.getCode().equals(rightItems.getCode()) && rightItems.getData() != null) {
                return rightItems.getData();
            }
        } catch (Exception e) {
            Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_RIGHT_ITEM_REMCORD_EXPORTSERVICE_GETRIGHTITEMS_ERROR,
                    String.format("活动id=%s,userPin=%s", MDC.get(SystemConstant.RX_LOGID), userPin));
        }
        return null;

    }


    @Override
    @JProfiler(jKey = "RightItemRecordExportServiceRpcImpl.queryRightItemRecordInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public RightItemRecordDTO queryRightItemRecordInfo(String userPin,Long beneficialId) {

        try {
            logger.info("RightItemRecordExportServiceRpcImpl -> queryRightItemRecordInfo | beneficialId={}",beneficialId);

            RightItemRecordQueryParam param = RightItemRecordQueryParam.builder().beneficialId(beneficialId)
                    .ownerPin(userPin).build();

            JsfResult<RightItemRecordDTO> jsfResult = rightItemRecordExportService.queryRightItemRecordInfo(param);
            logger.info("RightItemRecordExportServiceRpcImpl -> getRightItems |  jsfResult={}",JsonUtil.toJSONString(jsfResult));

            if (jsfResult == null || jsfResult.getData() == null){
                throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
            }

            return jsfResult.getData();
        }catch (Exception e){
            logger.error("RightItemRecordExportServiceRpcImpl -> queryRightItemRecordInfo | error",e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }

    }

    @Override
    @JProfiler(jKey = "RightItemRecordExportServiceRpcImpl.queryRightItemsCarryGroupUrl", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<RightItemCarryGroupUrlDTO> queryRightItemsCarryGroupUrl(RightItemQueryParam rightItemQueryParam) {
        try {
            logger.info("RightItemRecordExportServiceRpcImpl-->queryRightItemsCarryGroupUrl rightItemQueryParam={}", JsonUtil.toJSONString(rightItemQueryParam));
            JsfResult<Pagination<RightItemCarryGroupUrlDTO>> rightItems = rightItemRecordExportService.queryRightItemsCarryGroupUrl(rightItemQueryParam);
            logger.info("RightItemRecordExportServiceRpcImpl-->queryRightItemsCarryGroupUrl rightItems={}", JsonUtil.toJSONString(rightItems));
            if (rightItems != null && BusinessErrorCode.SUCCESS.getCode().equals(rightItems.getCode()) && rightItems.getData() != null) {
                return rightItems.getData();
            }
        } catch (Exception e) {
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_QUERY_RIGHT_ITEMS_CARRY_GROUP_URL,
                    String.format("logId=%s,userPin=%s,provider=%d", MDC.get(SystemConstant.RX_LOGID), rightItemQueryParam.getUserPin(),rightItemQueryParam.getProvider()));
        }
        return null;
    }

}
