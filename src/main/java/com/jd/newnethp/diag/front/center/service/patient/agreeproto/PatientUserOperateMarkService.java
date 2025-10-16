package com.jd.newnethp.diag.front.center.service.patient.agreeproto;

import com.jd.newnethp.diag.front.center.service.patient.card.param.ParamContext;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;

/**
 * 请填写类的描述
 *
 * @author wangyongpeng11
 * @date 2020-01-07 11:37
 */
public interface PatientUserOperateMarkService {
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

    /**
     * 是否已查看 - 要不要弹出
     * @return Result<Boolean>
     * @param userOperateMarkDTO
     */
    Boolean isReadContext(UserOperateMarkDTO userOperateMarkDTO, ParamContext paramContext);

    /**
     * 标记已查看 - 点击同意，进行标记
     * @return Result<Boolean>
     * @param userOperateMarkDTO
     */
    Boolean markReadContext(UserOperateMarkDTO userOperateMarkDTO,ParamContext paramContext);
}
