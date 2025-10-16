package com.jd.newnethp.diag.front.center.service.rpc.triage.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.b2c.base.export.error.DefaultErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.export.triage.dto.WaitReplyOrderSimplifiedInfoDTO;
import com.jd.newnethp.diag.export.triage.param.UserDoctorRelationQueryParam;
import com.jd.newnethp.diag.export.triage.service.TriageAssignExport;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.triage.TriageAssignExportRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 订单分派查询相关接口
 *
 * @author yinqikuo
 * @date 2021-01-05 15:35
 */
@Service
public class TriageAssignExportRpcImpl implements TriageAssignExportRpc {

    private Logger logger = LogUtil.getLogger(getClass());

    /**
     * 空闲医生pin
     */
    @Autowired
    private TriageAssignExport triageAssignExport;

    /**
     * 获取极速视频分配医生
     *
     * @param orderId
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.order.rpc.impl.TriageAssignExportRpcImpl.getFastVideoAssignPinByOrderId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String getFastVideoAssignPinByOrderId(Long orderId) {
        logger.info("TriageAssignExportRpcImpl->getFastVideoAssignPinByOrderId, orderId={}", orderId);
        RxClientDTO rxClientDTO = RxClientUtil.getRxClientDTO("");
        Result<String> pinByOrderId = triageAssignExport.getFastVideoAssignPinByOrderId(rxClientDTO, orderId);
        logger.info("TriageAssignExportRpcImpl->getFastVideoAssignPinByOrderId, result={}", JsonUtil.toJSONStringWithDateFormat(pinByOrderId));
        if (pinByOrderId != null && DefaultErrorCode.SUCCESS.getCode().equals(pinByOrderId.getCode())) {
            return pinByOrderId.getData();
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.order.rpc.impl.TriageAssignExportRpcImpl.queryUserDoctorRelationWaitReplyDiagList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<WaitReplyOrderSimplifiedInfoDTO> queryUserDoctorRelationWaitReplyDiagList(UserDoctorRelationQueryParam userDoctorRelationQueryParam) {
        logger.info("TriageAssignExportRpcImpl->queryUserDoctorRelationWaitReplyDiagList, userDoctorRelationQueryParam={}", JsonUtil.toJSONString(userDoctorRelationQueryParam));
        RxClientDTO rxClientDTO = RxClientUtil.getRxClientDTO("");
        Result<List<WaitReplyOrderSimplifiedInfoDTO>> waitReplyDiagList = triageAssignExport.queryUserDoctorRelationWaitReplyDiagList(rxClientDTO, userDoctorRelationQueryParam);
        logger.info("TriageAssignExportRpcImpl->getFastVideoAssignPinByOrderId, result={}", JsonUtil.toJSONStringWithDateFormat(waitReplyDiagList));
        if (waitReplyDiagList != null && DefaultErrorCode.SUCCESS.getCode().equals(waitReplyDiagList.getCode())) {
            return waitReplyDiagList.getData();
        }
        return null;
    }
}
