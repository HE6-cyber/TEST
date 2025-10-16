package com.jd.newnethp.diag.front.center.service.rpc.gift;


import com.jdh.gift.export.dto.GiftBuyPageDto;

/**
 * @author xuheng
 * @Classname GiftBuyPageExportRpc
 * @Description 礼物购买落地页
 * @Date 2024/10/16 下午5:22
 */
public interface GiftBuyPageExportRpc {

    /**
     * 按pageId查询礼物落地页
     * @param pageId
     * @return
     */
    GiftBuyPageDto getGiftBuyPageByPageId(Long pageId);
}
