package com.jd.newnethp.diag.front.center.service.patient.medicine;

import com.jd.newnethp.diag.front.center.export.patient.color.medicine.MedicineCategoryDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ApplyDrugInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ShoppingCartAddParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ShoppingCartInfoQueryParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ShoppingCartRemoveParam;
import com.jd.pop.nethp.base.export.common.JSFClientInfo;

import java.util.List;
import java.util.Map;

/**
 * 药品业务
 *
 * @author pengdeman
 */
public interface MedicineService {

    /**
     * 查询药品分类集合
     *
     * @param cateType 类目处方类型 1 处方药 2 OTC 不传查全部
     * @param cateLevel 药品分类等级
     * @return 药品分类集合
     */
    List<MedicineCategoryDTO> queryCategoryByType (Integer cateType, Integer cateLevel);
    List<MedicineCategoryDTO> queryCategoryByTypeV2 (Map map);

    /**
     * 查询购药箱信息
     *
     * @param queryParam
     * @param clientInfo
     * @return
     */
    List<ApplyDrugInfoDTO> getShoppingCartInfo(ShoppingCartInfoQueryParam queryParam, JSFClientInfo clientInfo);
    List<ApplyDrugInfoDTO> getShoppingCartInfoV2(ShoppingCartInfoQueryParam queryParam, JSFClientInfo clientInfo);

    /**
     * 操作减购药数量
     *
     * @param removeParam
     * @param clientInfo
     * @return
     */
    ApplyDrugInfoDTO removeFromShoppingCart(ShoppingCartRemoveParam removeParam, JSFClientInfo clientInfo);
    ApplyDrugInfoDTO removeFromShoppingCartV2(ShoppingCartRemoveParam removeParam, JSFClientInfo clientInfo);

    /**
     * 清空购药箱
     *
     * @param patientId
     * @return
     */
    Boolean truncateShoppingCart(Long patientId);
    Boolean truncateShoppingCartV2(Long patientId,String tenantType);

    /**
     * 批量添加购药箱
     *
     * @param batchAddParams
     * @return
     */
    Boolean batchAddToShopping(List<ShoppingCartAddParam> batchAddParams);
    Boolean batchAddToShoppingV2(List<ShoppingCartAddParam> batchAddParams);

    /**
     * 新增药品到购药箱
     *
     * @param addParam 新增药品信息
     * @return 添加结果
     */
    ApplyDrugInfoDTO addToShopping(ShoppingCartAddParam addParam);

    ApplyDrugInfoDTO addToShoppingV2(ShoppingCartAddParam addParam);
}
