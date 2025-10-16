package com.jd.newnethp.diag.front.center.service.rpc.gift;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.gift.export.dto.DonationRecordDto;
import com.jdh.gift.export.service.DonationRecordExport;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Classname DonationRecordExportRpcImpl
 * @Description 赠送记录Rpc
 * @Date 2024/8/16 上午10:08
 * @Created by xuheng
 */
@Service
public class DonationRecordExportRpcImpl implements DonationRecordExportRpc{
    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private DonationRecordExport donationRecordExport;
    @Override
    @JProfiler(jKey = "rpc.DonationRecordExportRpcImpl.pagedByDoneePinGiftTypes", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<DonationRecordDto> pagedByDoneePinGiftTypes(String doneePin, List<Integer> giftTypes,List<Integer> donationStatusList, Integer pageNo, Integer pageSize){
        logger.info("DonationRecordExportRpcImpl->pagedByDoneePinGiftTypes.before,doctorPin={},giftTypes={},donationStatusList={}pageNo={},pageSize={}",doneePin,giftTypes,donationStatusList,pageNo,pageSize);
        if (StringUtil.isBlank(doneePin) || CollectionUtil.isEmpty(giftTypes)){
            return null;
        }
        JsfResult<Pagination<DonationRecordDto>> jsfResult = donationRecordExport.pagedByDoneePinGiftTypes(doneePin,giftTypes,donationStatusList,pageNo,pageSize);
        logger.info("DonationRecordExportRpcImpl->pagedByDoneePinGiftTypes.after,doctorPin={},result:{}",doneePin, JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
            return jsfResult.getData();
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.DonationRecordExportRpcImpl.selectByRecordIdAndDoneePin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DonationRecordDto selectByRecordIdAndDoneePin(Long recordId,String doneePin){
        logger.info("DonationRecordExportRpcImpl->selectByRecordIdAndDoneePin.before,doctorPin={},recordId={}",doneePin,recordId);
        if (StringUtil.isBlank(doneePin) || recordId == null){
            return null;
        }
        JsfResult<DonationRecordDto> jsfResult = donationRecordExport.selectByRecordIdAndDoneePin(recordId, doneePin);
        logger.info("DonationRecordExportRpcImpl->selectByRecordIdAndDoneePin.after,doctorPin={},result:{}",doneePin, JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
            return jsfResult.getData();
        }
        return null;
    }
    @Override
    @JProfiler(jKey = "rpc.DonationRecordExportRpcImpl.getNewestDonationByDoneePinOrderId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DonationRecordDto getNewestDonationByDoneePinOrderId(String doneePin, Long orderId){
        logger.info("DonationRecordExportRpcImpl->getNewestDonationByDoneePinOrderId.before,doctorPin={},orderId={}",doneePin,orderId);
        if (StringUtil.isBlank(doneePin) || orderId == null){
            return null;
        }
        JsfResult<DonationRecordDto> jsfResult = donationRecordExport.getNewestDonationByDoneePinOrderId(doneePin, orderId);
        logger.info("DonationRecordExportRpcImpl->getNewestDonationByDoneePinOrderId.after,doctorPin={},result:{}",doneePin, JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
            return jsfResult.getData();
        }
        return null;
    }

}
