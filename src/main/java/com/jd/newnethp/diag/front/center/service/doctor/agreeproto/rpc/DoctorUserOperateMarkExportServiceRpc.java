package com.jd.newnethp.diag.front.center.service.doctor.agreeproto.rpc;


import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;

/**
 * 请填写类的描述
 *
 * @author wangyongpeng11
 * @date 2020-01-07 11:41
 */
public interface DoctorUserOperateMarkExportServiceRpc {
    /**
     * 是否已查看 - 要不要弹出
     * @return Result<Boolean>
     * @param userOperateMarkDTO
     */
    Boolean isRead(UserOperateMarkDTO userOperateMarkDTO);

    /**
     * 标记已查看 - 点击同意，进行标记
     * @return Result<Boolean>
     * @param userOperateMarkDTO
     */
    Boolean markRead(UserOperateMarkDTO userOperateMarkDTO);
}
