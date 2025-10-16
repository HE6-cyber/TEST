package com.jd.newnethp.diag.front.center.service.rpc.media.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.media.RecordExportRpc;
import com.jd.newnethp.media.diag.export.media.RecordExport;
import com.jd.newnethp.media.diag.export.media.dto.MeetingCallRecordSumDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author chenweixu3
 * @date 2022/4/1 9:54 AM
 **/
@Service
public class RecordExportRpcImpl implements RecordExportRpc {

    private static final Logger logger = LogUtil.getLogger(RecordExportRpcImpl.class);

    @Autowired
    private RecordExport recordExport;

    @Override
    @JProfiler(jKey = "FC-rpc-RecordExportRpcImpl.queryRecordSumByBusIdAndType", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<MeetingCallRecordSumDTO> queryRecordSumByBusIdAndType(String businessId, String businessType) {
        logger.info("RecordExportRpcImpl#queryRecordSumByBusIdAndType -> businessId:{}, businessType:{}", businessId, businessType);
        if (StringUtil.hasBlank(businessId, businessType)) {
            logger.info("RecordExportRpcImpl#queryRecordSumByBusIdAndType -> 参数错误");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            Result<List<MeetingCallRecordSumDTO>> result = recordExport.queryRecordSumByBusIdAndType(RxClientUtil.getRxClientDTO(null), businessId, businessType);
            logger.info("RecordExportRpcImpl#queryRecordSumByBusIdAndType -> result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("RecordExportRpcImpl#queryRecordSumByBusIdAndType -> has error businessId:{}, businessType:{}", businessId, businessType, e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

}