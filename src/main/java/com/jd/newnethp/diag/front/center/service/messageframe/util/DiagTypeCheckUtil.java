package com.jd.newnethp.diag.front.center.service.messageframe.util;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.SubmitOrderBusinessSceneEnum;
import com.jd.newnethp.diag.front.center.common.enums.VenderIdEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.patient.center.export.core.enums.BusinessSceneEnum;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.trade.center.export.core.enums.DiagTypeEnum;
import com.jd.newnethp.trade.center.export.core.enums.OrderSourceEnum;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

/**
 * 问诊单类型校验
 *
 * @author jinxin25
 * @date 2019-04-22 22:22:22
 */
@Slf4j
public class DiagTypeCheckUtil {
    /**
     * 是否 bpin下单的药诊店订单
     *
     * @param diagType
     * @param orderSource
     * @return boolean
     */
    public static boolean whetherYaoZhenDianBpinOrder(Integer diagType, Integer orderSource) {
        return DiagTypeEnum.IMAGE_TEXT_DRUG_STORE_DIAG.getId().equals(diagType) && OrderSourceEnum.DRUG_STORE.getId().equals(orderSource);
    }

    /**
     * @param diagInfoTransferDTO
     * @return boolean
     */
    public static boolean whetherReportReadingOrder(DiagInfoTransferDTO diagInfoTransferDTO) {
        if (diagInfoTransferDTO == null || StringUtil.isEmpty(diagInfoTransferDTO.getInnerBusinessData())) {
            return false;
        }
        if (!DiagTypeEnum.IMAGE_TEXT_FAST_DIAG.getId().equals(diagInfoTransferDTO.getDiagType())) {
            return false;
        }
        InnerBusinessData innerBusinessData = null;
        try {
            innerBusinessData = JsonUtil.parseObject(diagInfoTransferDTO.getInnerBusinessData(), InnerBusinessData.class);
        } catch (Exception e) {
            // do nothing
        }
        boolean result =
                innerBusinessData != null
                &&
                (
                    BusinessSceneEnum.REPORT.getType().equals(innerBusinessData.getBusinessScene())
                    || 456 == innerBusinessData.getBusinessScene() || 427 == innerBusinessData.getBusinessScene()
                );
        return result;
    }

    /**
     * 是否为家医京医速诊问诊单
     *
     * @param diagInfoTransferDTO
     * @return
     */
    public static boolean whetherFamilyDoctorOrder(DiagInfoTransferDTO diagInfoTransferDTO) {
        if (diagInfoTransferDTO == null || StringUtil.isEmpty(diagInfoTransferDTO.getInnerBusinessData())) {
            return false;
        }
        if (!DiagTypeEnum.IMAGE_TEXT_FULL_TIME.getId().equals(diagInfoTransferDTO.getDiagType())) {
            return false;
        }
        InnerBusinessData innerBusinessData = null;
        try {
            innerBusinessData = JsonUtil.parseObject(diagInfoTransferDTO.getInnerBusinessData(), InnerBusinessData.class);
        } catch (Exception e) {
            // do nothing
        }
        boolean result =
                innerBusinessData != null
                        &&
                        (
                                BusinessSceneEnum.FAMILY_DIAG_FREE.getType().equals(innerBusinessData.getBusinessScene())
                                        || BusinessSceneEnum.FAMILY_DIAG.getType().equals(innerBusinessData.getBusinessScene())
                        );
        return result;
    }

    public static boolean whetherMedicineEnterpriseSkuOrder(DiagInfoTransferDTO diagInfoTransferDTO) {
        if (diagInfoTransferDTO == null || StringUtil.isBlank(diagInfoTransferDTO.getInnerBusinessData())) {
            return false;
        }
        InnerBusinessData innerBusinessData = null;
        try {
            innerBusinessData = JsonUtil.parseObject(diagInfoTransferDTO.getInnerBusinessData(), InnerBusinessData.class);
        } catch (Exception e) {
            // do nothing
        }
        return innerBusinessData != null && BusinessSceneEnum.NUTRITIONAL_DEPARTMENT_SKU.getType().equals(innerBusinessData.getBusinessScene());
    }

    /**
     * Method whetherPriNhpOrder
     * 判断是否是私域医院订单
     *
     * @param venderId of type Long
     * @return boolean
     */
    public static boolean whetherPriNhpOrder(Long venderId) {
        return venderId != null && !VenderIdEnum.JINGDONG.getId().equals(venderId);
    }

    public static boolean whetherApplyMedicine(DiagInfoTransferDTO diagInfoTransferDTO) {
        if (Objects.isNull(diagInfoTransferDTO) || StringUtil.isBlank(diagInfoTransferDTO.getInnerBusinessData())) {
            return false;
        }
        InnerBusinessData innerBusinessData = null;
        try {
            innerBusinessData = JsonUtil.parseObject(diagInfoTransferDTO.getInnerBusinessData(), InnerBusinessData.class);
        } catch (Exception e) {
            log.error("DiagTypeCheckUtil->whetherApplyMedicine->error", e);
        }
        log.info("DiagTypeCheckUtil->whetherApplyMedicine->innerBusinessData={}", JsonUtil.toJSONString(innerBusinessData));
        return Objects.nonNull(innerBusinessData) && Objects.nonNull(innerBusinessData.getBusinessScene())
                && (SubmitOrderBusinessSceneEnum.APPLY_PRESCRIBE.getScenen().equals(innerBusinessData.getBusinessScene().toString())
                || SubmitOrderBusinessSceneEnum.ZERO_PRESCRIPTION_CLINIC.getScenen().equals(innerBusinessData.getBusinessScene().toString()));
    }
}