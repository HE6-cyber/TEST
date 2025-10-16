package com.jd.newnethp.diag.front.center.service.rpc.gift;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.gift.export.dto.GiftDto;
import com.jdh.gift.export.service.GiftExport;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Classname GiftExportRpcImpl
 * @Description 礼物rpc
 * @Date 2024/8/16 下午2:18
 * @Created by xuheng
 */
@Service
public class GiftExportRpcImpl implements GiftExportRpc{
    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private GiftExport giftExport;

    @Override
    @JProfiler(jKey = "rpc.GiftExportRpcImpl.pageByGiftType", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<GiftDto> pageByGiftType(List<Integer> giftType, Integer pageNo, Integer pageSize){
        logger.info("GiftExportRpcImpl->pagedByGiftType.before,giftType={},pageNo={},pageSize={}",giftType,pageNo,pageSize);
        if (CollectionUtil.isEmpty(giftType)){
            return null;
        }
        JsfResult<Pagination<GiftDto>> jsfResult = giftExport.pagedByGiftType(giftType, pageNo, pageSize);
        logger.info("GiftExportRpcImpl->pagedByGiftType.after,result:{}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
            return jsfResult.getData();
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.GiftExportRpcImpl.batchGiftByGiftIds", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<GiftDto> batchGiftByGiftIds(List<Long> giftIds){
        logger.info("GiftExportRpcImpl->batchGiftByGiftIds.before,giftIds={}",giftIds);
        if (CollectionUtil.isEmpty(giftIds)){
            return null;
        }
        JsfResult<List<GiftDto>> jsfResult = giftExport.batchGiftByGiftIds(giftIds);
        logger.info("GiftExportRpcImpl->batchGiftByGiftIds.after,result:{}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
            return jsfResult.getData();
        }
        return null;
    }
}
