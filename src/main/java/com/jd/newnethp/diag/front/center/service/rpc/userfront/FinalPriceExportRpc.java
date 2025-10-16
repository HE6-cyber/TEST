package com.jd.newnethp.diag.front.center.service.rpc.userfront;

import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceParam;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceResultDTO;

/**
 * @author zhangkai317
 * 最终到手价计算
 */
public interface FinalPriceExportRpc {
    /**
     * 计算最终到手价
     * @param param
     * @return
     */
    JdhFinalPriceResultDTO getJdhFinalPrice(JdhFinalPriceParam param);
}
