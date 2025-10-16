package com.jd.newnethp.diag.front.center.service.rpc.drug;

import com.jdh.medicine.instrument.platform.export.medicine.dto.drug.query.BatchDrugQueryDTO;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drug.query.DrugDetailInfoQueryDTO;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drug.reponse.DrugDetailInfoDTO;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drug.reponse.DrugInformationDTO;

import java.util.List;

public interface BpDrugInfoExportRpc {

    /**
     * 根据drugskuid，从药品库获取该 skuid 对应 drugid 的功能主治和用法用量等信息
     * @param drugSkuId
     * @return
     */
    DrugDetailInfoDTO getBpDrugDetailInfo(Long drugSkuId);

    /**
     * 根据drugskuid，从药品库获取该 skuid 对应 drugid 的功能主治和用法用量等信息
     * @param dto
     * @return
     */
    DrugDetailInfoDTO getBpDrugDetailInfoNew(DrugDetailInfoQueryDTO dto);


    /**
     * 批量查询药物信息
     *
     * @param drugToSkuListParam 药物sku参数列表
     * @return {@link List}<{@link DrugInformationDTO}>
     */
    List<DrugInformationDTO> batchQueryDrugInfo(BatchDrugQueryDTO drugToSkuListParam);

}
