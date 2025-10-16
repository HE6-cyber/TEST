package com.jd.newnethp.diag.front.center.service.rpc.review;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.newnethp.diag.review.center.export.dto.MarketingBubblePictureDTO;
import com.jd.newnethp.diag.review.center.export.dto.MarketingBubblePictureParamDTO;

/**
 * 营销气泡配置RPC
 *
 * @author pengdeman
 */
public interface MarketingBubblePictureExportRpc {

    /**
     * 查询营销标签配置
     * 文档：https://cf.jd.com/pages/viewpage.action?pageId=1233332005
     *
     * @param param 查询入参
     * @return 配置信息
     */
    MarketingBubblePictureDTO getMarketingBubblePictureInfo(MarketingBubblePictureParamDTO param);


    /**
     * 我京气泡使用的是否新人
     *
     * @param userPin
     * @return
     */
    Boolean isNewUserByBubble(String userPin);
}
