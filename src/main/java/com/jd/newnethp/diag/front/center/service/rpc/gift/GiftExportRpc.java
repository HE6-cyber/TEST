package com.jd.newnethp.diag.front.center.service.rpc.gift;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jdh.gift.export.dto.GiftDto;

import java.util.List;

/**
 * @Classname GiftExportRpc
 * @Description 礼物rpc
 * @Date 2024/8/16 下午2:18
 * @Created by xuheng
 */
public interface GiftExportRpc {

    /**
     * 按giftType分页查询
     * @param giftType
     * @param pageNo
     * @param pageSize
     * @return
     */
    Pagination<GiftDto> pageByGiftType(List<Integer> giftType, Integer pageNo, Integer pageSize);

    /**
     * 按照giftId批量查询礼物信息
     * @param giftIds
     * @return
     */
    List<GiftDto> batchGiftByGiftIds(List<Long> giftIds);
}
