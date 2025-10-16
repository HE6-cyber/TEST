package com.jd.newnethp.diag.front.center.service.patient.agreeproto;

import com.jd.newnethp.diag.front.center.service.patient.card.param.ParamContext;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;

/**
 * 请填写类的描述
 *  简单写个前后过滤，
 * @author liujiangshan1
 * @date 2022-08-03 20:21
 */
public interface OperateMarkPostFilter {
    /**
     * 标记之前执行
     * @param userOperateMarkDTO
     * @param paramContext
     */
    void postMarkBefore(UserOperateMarkDTO userOperateMarkDTO, ParamContext paramContext);

    void postMarkAfter(UserOperateMarkDTO userOperateMarkDTO, ParamContext paramContext,Boolean result);

    void postReadBefore(UserOperateMarkDTO userOperateMarkDTO, ParamContext paramContext);

    void postReadAfter(UserOperateMarkDTO userOperateMarkDTO, ParamContext paramContext,Boolean result);
}
