package com.jd.newnethp.diag.front.center.service.patient.base.rpc;

import com.jd.newnethp.cps.center.export.dto.inspection.*;

/**
 * 检验单服务
 * @author yangqijie
 */
public interface InspectionQueryService {

    /**
     * 查询检验单
     *
     * @return
     */
    InspectSheetInfoDTO queryInspectSheetBySheetId(String userPin, Long sheetId);

    /**
     * 查询检查单
     * @param userPin
     * @param sheetId
     * @return
     */
    ExamineSheetDTO queryExamineBySheetId(String userPin, Long sheetId);

    /**
     * 根据检验单Id查sku信息
     * @param userPin
     * @param sheetId
     * @return
     */
    InspectSheetCouponDTO querySkuBySheetIdForCoupon(String userPin, Long sheetId);

    /**
     * 查询skuId对应检查项目是否可上门服务
     * @param skuPerformableParam
     * @return
     */
    InspectSkuPerformableDTO checkInspectSkuPerformable(InspectSkuPerformableParam skuPerformableParam);

}
