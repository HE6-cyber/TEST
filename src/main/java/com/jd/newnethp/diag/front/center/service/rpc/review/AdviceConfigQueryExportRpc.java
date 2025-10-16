package com.jd.newnethp.diag.front.center.service.rpc.review;

import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceConfigDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceParamDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceSkuDTO;

import java.util.List;

public interface AdviceConfigQueryExportRpc {


    /**
     * 根据物料批量查询咨询配置信息
     *
     * @param adviceParamDTOS
     * @return
     */
    List<AdviceAssociateDTO> queryAdviceByMaterial(List<AdviceParamDTO> adviceParamDTOS);

    /**
     * 根据物料查询咨询配置信息
     *
     * @param adviceParamDTO
     * @return
     */
    AdviceAssociateDTO singleQueryAdviceByMaterial(AdviceParamDTO adviceParamDTO);


    /**
     * 根据配置id及物料查询模板信息
     *
     * @param adviceParamDTO
     * @return
     */
    AdviceAssociateDTO queryByConfigAndMaterial(AdviceParamDTO adviceParamDTO);

    /**
     * 按sku查询非医配置，有优先级，sku>店铺>类目，rpc接口内会用sku查店铺和类目
     * @param adviceSkuDTO
     * @return
     */
    AdviceConfigDTO queryAdviceConfigBySkuId(AdviceSkuDTO adviceSkuDTO);

    /**
     * 无物料查询
     * @param paramDTO
     * @return
     */
    AdviceAssociateDTO queryNoMaterialNoChannel(AdviceParamDTO paramDTO);


    AdviceAssociateDTO queryConfigAndPlusByMaterial(AdviceParamDTO paramDTO);

}
