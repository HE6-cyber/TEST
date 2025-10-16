package com.jd.newnethp.diag.front.center.service.rpc.rxcenter;

import com.jd.nethp.rx.doctor.export.dto.DrugInfoDTO;
import com.jd.nethp.rx.doctor.export.dto.DrugSkuInfoDTO;
import com.jd.nethp.rx.doctor.export.dto.PatientDrugStockDTO;
import com.jd.nethp.rx.doctor.export.dto.RxSkuAdjustApplyResultsDTO;
import com.jd.nethp.rx.doctor.export.param.*;
import com.jd.newnethp.diag.patient.center.export.core.dto.PersonalCenterParam;
import com.jd.pop.nethp.auditrx.export.dto.DiagListQueryDrugDTO;
import com.jd.pop.nethp.auditrx.export.dto.PatientRxInfoDTO;
import com.jd.pop.nethp.auditrx.export.dto.RxDetailDTO;
import com.jd.pop.nethp.auditrx.export.dto.RxInfoDTO;
import com.jd.pop.nethp.auditrx.export.param.RxInfoParam;

import java.util.List;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/8/23 10:10
 */
public interface RxCenterPatientExportServiceRpc {

    Integer getRxNumByPin(PersonalCenterParam personalCenterParam);


     List<RxInfoDTO> findRxInfoListByDiagId(Long diagId, String userPin);

    /**
     * 保存调药申请
     * @param saveRxSkuAdjustApplyParam
     * @return
     */
    Boolean saveRxSkuAdjust(SaveRxSkuAdjustApplyParam saveRxSkuAdjustApplyParam);

    /**
     * 根据处方ID获取处方详情(包含处方信息和药品信息)
     *
     * @param rxId       处方ID
     * @param patientPin 患者PIN
     * @return
     */
    RxDetailDTO getRxDetailByRxId(Long rxId, String patientPin);

    List<PatientRxInfoDTO> findRxInfoList(RxInfoParam rxInfoParam);
    /**
     * 查询是否有调药申请
     * @param selectRxSkuAdjustApplyParam
     * @return
     */
    RxSkuAdjustApplyResultsDTO selectRxSkuAdjustApply(SelectRxSkuAdjustApplyParam selectRxSkuAdjustApplyParam);

    /**
     * 查询本次续方药品列表
     *
     * @param queryReDrugParam 查询参数
     * @return 本次续方药品列表
     */
    List<DrugSkuInfoDTO> queryReDrugInfo (QueryReDrugParam queryReDrugParam);

    /**
     * 查询处方 药品限购信息
     * @param paramList
     * @return
     */
    List<DrugInfoDTO> searchDrugInfo(List<DrugSearchParam> paramList);

    /**
     * 库存查询
     * @param param
     * @return
     */
    PatientDrugStockDTO queryPatientDrugStock(queryPatientDrugStockParam param);

    /**
     * 查处方信息
     * @param userPin
     * @param diagId
     * @param tenantType
     * @return
     */
    DiagListQueryDrugDTO queryDrugDTOByTenantType(String userPin,Long diagId,String tenantType);

    /**
     * 根据问诊ID获取最新一条处方
     * @param diagId
     * @param patientPin
     * @return
     */
    RxInfoDTO getLastRxInfoByDiagId(Long diagId, String patientPin);

}
