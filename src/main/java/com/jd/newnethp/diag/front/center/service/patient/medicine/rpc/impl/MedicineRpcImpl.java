package com.jd.newnethp.diag.front.center.service.patient.medicine.rpc.impl;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.service.patient.medicine.rpc.MedicineRpc;
import com.jdh.medicine.instrument.platform.base.common.standard.Page;
import com.jdh.medicine.instrument.platform.base.common.standard.Result;
import com.jdh.medicine.instrument.platform.export.base.ClientInfo;
import com.jdh.medicine.instrument.platform.export.medicine.dto.directory.CategoryDTO;
import com.jdh.medicine.instrument.platform.export.medicine.dto.directory.query.QueryCategoryByTypeParam;
import com.jdh.medicine.instrument.platform.export.medicine.export.directory.BPDrugDirectoryExport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * 药品rpc实现
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class MedicineRpcImpl implements MedicineRpc {

    @Resource
    private BPDrugDirectoryExport bpDrugDirectoryExport;

    @Override
    public List<CategoryDTO> queryCategoryByType (Integer cateType, Integer cateLevel) {
        log.info("MedicineRpcImpl->queryCategoryByType->cateType={}, cateLevel={}", cateType, cateLevel);
        List<CategoryDTO> categoryResult = null;
        QueryCategoryByTypeParam queryCategoryByTypeParam = new QueryCategoryByTypeParam();
        queryCategoryByTypeParam.setCateLevel(cateLevel);
        queryCategoryByTypeParam.setCateType(cateType);
        Result<Page<CategoryDTO>> result = bpDrugDirectoryExport.queryCategoryByType(new ClientInfo(FrontConstant.APP_NAME, FrontConstant.APP_NAME), queryCategoryByTypeParam);
        log.info("MedicineRpcImpl->queryCategoryByType->result={}", JsonUtil.toJSONString(result));
        if (Objects.nonNull(result) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && Objects.nonNull(result.getData())) {
            categoryResult = result.getData().getData();
        }
        return categoryResult;
    }
}
