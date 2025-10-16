package com.jd.newnethp.diag.front.center.service.patient.activity.rpc;

import com.jd.medicine.inventory.export.dto.DeductionActivityDTO;
import com.jd.medicine.inventory.export.dto.FictitiousActivityDTO;

import java.util.List;

/**
 * 创建用户活动rpc服务
 *
 * @author liuxiaoye9
 * @date 2024-09-10 16:53
 */
public interface ActivityManageExportServiceRpc {

    /**
     * 创建用户活动
     * @param deductionActivityDTO
     * @return
     */
    Boolean createActivity(DeductionActivityDTO deductionActivityDTO);

    /**
     * 通过活动类型查询活动详情
     * @param deductionActivityDTO
     * @return
     */
    List<FictitiousActivityDTO> queryActivityDetailByActivityTypeId(DeductionActivityDTO deductionActivityDTO);

}
