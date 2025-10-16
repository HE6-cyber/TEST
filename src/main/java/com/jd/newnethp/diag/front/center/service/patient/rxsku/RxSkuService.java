package com.jd.newnethp.diag.front.center.service.patient.rxsku;

import com.jd.nethp.rx.doctor.export.param.QueryReDrugParam;
import com.jd.newnethp.diag.front.center.export.patient.color.rxSku.RxReDrugInfoDTO;

/**
 * 处方商品相关
 *
 * @author pengdeman
 */
public interface RxSkuService {

    /**
     * 查询本次续方药品信息
     *
     * @param queryReDrugParam 查询参数
     * @return 本次续方药品信息
     */
    RxReDrugInfoDTO queryReDrugInfo (QueryReDrugParam queryReDrugParam);
}
