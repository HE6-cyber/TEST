package com.jd.newnethp.diag.front.center.service.patient.medicine.rpc;

import com.jdh.medicine.instrument.platform.export.medicine.dto.directory.CategoryDTO;

import java.util.List;

/**
 * 药品相关rpc
 *
 * @author pengdeman
 */
public interface MedicineRpc {

    /**
     * 查询药品类目集合
     *
     * @param cateType 类目处方类型 1 处方药 2 OTC 不传查全部
     * @param cateLevel 类目等级
     * @return 类目集合
     */
    List<CategoryDTO> queryCategoryByType (Integer cateType, Integer cateLevel);
}
