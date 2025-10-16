package com.jd.newnethp.diag.front.center.service.patient.agreeproto.rpc;

import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;

/**
 * 请填写类的描述
 *
 * @author wangyongpeng11
 * @date 2020-01-07 11:41
 */
public interface PatientUserOperateMarkServiceRpc {
    /**
     * 是否已查看 - 要不要弹出
     * @return Result<Boolean>
     */
    Boolean isRead(UserOperateMarkDTO userOperateMarkDTO);

    /**
     * 标记已查看 - 点击同意，进行标记
     * @return Result<Boolean>
     */
    Boolean markRead(UserOperateMarkDTO userOperateMarkDTO);
}
