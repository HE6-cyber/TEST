package com.jd.newnethp.diag.front.center.service.rpc.gift;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.gift.export.dto.GiftBuyPageDto;
import com.jdh.gift.export.param.GiftBuyPageParam;
import com.jdh.gift.export.service.GiftBuyPageExport;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author xuheng
 * @Classname GiftBuyPageExportRpcImpl
 * @Description 礼物购买落地页
 * @Date 2024/10/16 下午5:25
 */
@Service
public class GiftBuyPageExportRpcImpl implements GiftBuyPageExportRpc{
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private GiftBuyPageExport giftBuyPageExport;
    @Override
    @JProfiler(jKey = "rpc.GiftBuyPageExportRpcImpl.getGiftBuyPageByPageId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public GiftBuyPageDto getGiftBuyPageByPageId(Long pageId) {
        logger.info("GiftBuyPageExportRpcImpl->getGiftBuyPageByPageId.before,pageId={}",pageId);
        if (pageId == null){
            return null;
        }
        GiftBuyPageParam giftBuyPageParam = new GiftBuyPageParam();
        giftBuyPageParam.setPageId(pageId);
        JsfResult<GiftBuyPageDto> jsfResult = giftBuyPageExport.getGiftBuyPageByPageId(giftBuyPageParam, RxClientUtil.getNhpClientInfo());
        logger.info("GiftBuyPageExportRpcImpl->getGiftBuyPageByPageId.after,result:{}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
            return jsfResult.getData();
        }
        return null;
    }
}
