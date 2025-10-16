package com.jd.newnethp.diag.front.center.service.patient.inspection;

import com.jd.newnethp.diag.front.center.common.domain.InspectionParamDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.InspectionAndSkuDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.PhysicalDiagOrderResult;

/**
 * 检验单相关服务
 *
 * @author dupenglun
 * @date 2020-09-27 10:51
 */
public interface InspectionService {

    InspectionAndSkuDTO getInspectionDetailAndSkuInfoList(Long inspectionSheetId, String loginPin);

    /**
     * 小鸟快验体检检验单报告解读定向下单
     *
     *
     * @param userPin
     * @param param
     * @return
     */
    PhysicalDiagOrderResult submitOrder(String userPin, InspectionParamDTO param);
}
