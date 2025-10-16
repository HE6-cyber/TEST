package com.jd.newnethp.diag.front.center.service.rpc.gift;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jdh.gift.export.dto.DonationRecordDto;

import java.util.List;

/**
 * @Classname DonationRecordExportRpc
 * @Description 赠送记录Rpc
 * @Date 2024/8/16 上午10:06
 * @Created by xuheng
 */
public interface DonationRecordExportRpc {
    /**
     * 按受赠人、礼物类型分页查询已接收礼物
     * @param doneePin
     * @param giftType
     * @param pageNo
     * @param pageSize
     * @return
     */
    Pagination<DonationRecordDto> pagedByDoneePinGiftTypes(String doneePin, List<Integer> giftTypes,List<Integer> donationStatusList, Integer pageNo, Integer pageSize);


    /**
     * 根据受赠记录ID和受赠PIN查询受赠信息
     * @param recordId
     * @param doneePin
     * @return
     */
    DonationRecordDto selectByRecordIdAndDoneePin(Long recordId,String doneePin);


    /**
     * 按受赠人pin和订单号 获取最新礼物受赠信息
     * @param doneePin
     * @param orderId
     * @return
     */
    DonationRecordDto getNewestDonationByDoneePinOrderId(String doneePin, Long orderId);
}
