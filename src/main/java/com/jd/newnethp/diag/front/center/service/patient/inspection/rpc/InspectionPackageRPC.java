package com.jd.newnethp.diag.front.center.service.patient.inspection.rpc;

import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.compatible.skurecommend.ServiceTypeMessageDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.DiagOrderSubmitResult;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.submit.StableDiagOrderExportParam;
import com.jd.newnethp.diag.patient.center.export.core.dto.healthrecord.PatientInfoDetailDTO;

import java.util.List;

/**
 * 检验套餐详情相关接口
 *
 * @author dupenglun
 * @date 2020-09-28 09:14
 */
public interface InspectionPackageRPC {

    /**
     * 获取检验套餐商品详情
     *
     * @param skuIds
     * @return
     */
    List<ServiceTypeMessageDTO> getInspectionPackageDetails(List<String> skuIds);

    /**
     * 根据业务单号查询问诊信息
     *
     * @param businessId
     * @return
     */
    DiagInfoDTO getNethpDiagInfoByBusinessId(String businessId, String userPin);

    /**
     * 小鸟快验体检检验单报告解读定向下单
     *
     * @param stableDiagOrderExportParam
     * @return
     */
    DiagOrderSubmitResult submitOrder(StableDiagOrderExportParam stableDiagOrderExportParam);

    /**
     * 查询历史患者详情
     * 患者信息来源：
     * 1、健康档案
     * 2、医患关系
     *
     * @param userPin
     * @param patientId
     * @return
     */
    PatientInfoDetailDTO getPatientDetailInfo(String userPin, Long patientId);

}
