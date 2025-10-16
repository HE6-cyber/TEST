package com.jd.newnethp.diag.front.center.service.rpc.triage;

import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.newnethp.diag.export.triage.dto.WaitReplyOrderSimplifiedInfoDTO;
import com.jd.newnethp.diag.export.triage.param.UserDoctorRelationQueryParam;

import java.util.List;

/**
 * 订单分派查询相关接口
 *
 * @author yinqikuo
 * @date 2021-01-05 15:33
 */
public interface TriageAssignExportRpc {

    /**
     * 获取极速视频分配医生
     *
     * @param orderId
     * @return
     */
    String getFastVideoAssignPinByOrderId(Long orderId);


    /**
     * 查待接诊的订单
     * @param userDoctorRelationQueryParam
     * @return
     */
    List<WaitReplyOrderSimplifiedInfoDTO> queryUserDoctorRelationWaitReplyDiagList(UserDoctorRelationQueryParam userDoctorRelationQueryParam);
}
