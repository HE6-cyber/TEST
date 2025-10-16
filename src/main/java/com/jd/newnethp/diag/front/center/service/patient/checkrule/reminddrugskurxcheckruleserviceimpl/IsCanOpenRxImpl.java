package com.jd.newnethp.diag.front.center.service.patient.checkrule.reminddrugskurxcheckruleserviceimpl;

import com.jd.medicine.b2c.app.domain.AddressRequestDto;
import com.jd.medicine.b2c.app.domain.nethp.SkuInfoDto;
import com.jd.medicine.b2c.app.domain.nethp.response.DrugAvailableResponse;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.export.dto.param.RemindDrugSkuRxParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DrugSkuStatusDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.RemindDrugSkuConfigDTO;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.RemindDrugSkuRxCheckRuleService;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SkuInfoVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.ProductInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.address.AddressInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.medicine.NethpPrescriptDrugQueryExportRpc;
import com.jdh.b2c.export.dto.address.AddressInfoDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 是否可开放
 * author zhangshaodi
 *
 * @date 2022/8/28 16:20
 */
@Service("isCanOpenRx")
public class IsCanOpenRxImpl implements RemindDrugSkuRxCheckRuleService {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private AddressInfoExportRpc addressInfoExportRpc;
    @Autowired
    private NethpPrescriptDrugQueryExportRpc nethpPrescriptDrugQueryExportRpc;
    @Autowired
    private ProductInfoRpc productInfoRpc;
    @Override
    public DrugSkuStatusDTO checkRule(RemindDrugSkuRxParam remindDrugSkuRxParam,RemindDrugSkuConfigDTO remindDrugSkuConfigDTO) {
        DrugSkuStatusDTO drugSkuStatusDTO = new DrugSkuStatusDTO();
        drugSkuStatusDTO.setWhetherRemind(false);

        Long drugSkuId = remindDrugSkuRxParam.getDrugSkuId();
        String userPin = remindDrugSkuRxParam.getUserPin();

        if(remindDrugSkuConfigDTO.getCheckCanOpenRx() != null && !remindDrugSkuConfigDTO.getCheckCanOpenRx()){
            drugSkuStatusDTO.setContinueOrNot(false);
            logger.info("SubmitOrderPageServiceImpl-->isCanOpenRx userPin={},not check isCanOpenRx",userPin);
            return drugSkuStatusDTO;
        }

        setDrugSkuName(remindDrugSkuRxParam,remindDrugSkuConfigDTO);
        String productName = remindDrugSkuConfigDTO.getProductName();
        //获取是否可开方信息
        Map<Long, DrugAvailableResponse> skuCanOpenRxDetail = getSkuCanOpenRxDetail(userPin, drugSkuId, remindDrugSkuConfigDTO);
        if(skuCanOpenRxDetail == null || skuCanOpenRxDetail.get(drugSkuId) == null){
            logger.info("SubmitOrderPageServiceImpl-->isCanOpenRx userPin={},skuCanOpenRxDetail is null",userPin);
            drugSkuStatusDTO.setContinueOrNot(false);
            return drugSkuStatusDTO;
        }

        DrugAvailableResponse drugAvailableResponse = skuCanOpenRxDetail.get(drugSkuId);

        //noSale true:是全网禁售，false:不是全网禁售
        Boolean noSale = drugAvailableResponse.getNoSale();
        if(noSale != null && noSale){
            logger.info("SubmitOrderPageServiceImpl-->isCanOpenRx userPin={},drugSkuId={},是全网禁售",userPin,drugSkuId);
            drugSkuStatusDTO.setWhetherRemind(true);
            drugSkuStatusDTO.setReason(remindDrugSkuConfigDTO.getUnavailableReason().get("noSale").replace("{productName}",productName));
            drugSkuStatusDTO.setContinueOrNot(false);
            return drugSkuStatusDTO;
        }

        //skuStatus true:商品已下架，false:商品未下架
        Boolean skuStatus = drugAvailableResponse.getSkuStatus();
        if(skuStatus != null && skuStatus){
            logger.info("SubmitOrderPageServiceImpl-->isCanOpenRx userPin={},drugSkuId={},商品已下架",userPin,drugSkuId);
            drugSkuStatusDTO.setWhetherRemind(true);
            drugSkuStatusDTO.setReason(remindDrugSkuConfigDTO.getUnavailableReason().get("skuStatus").replace("{productName}",productName));
            drugSkuStatusDTO.setContinueOrNot(false);
            return drugSkuStatusDTO;
        }

        //hasStock true:有库存，false:无库存
        Boolean hasStock = drugAvailableResponse.getHasStock();
        if(hasStock != null && !hasStock){
            logger.info("SubmitOrderPageServiceImpl-->isCanOpenRx userPin={},drugSkuId={},商品无库存",userPin,drugSkuId);
            drugSkuStatusDTO.setWhetherRemind(true);
            drugSkuStatusDTO.setReason(remindDrugSkuConfigDTO.getUnavailableReason().get("hasStock").replace("{productName}",productName));
            drugSkuStatusDTO.setContinueOrNot(false);
            return drugSkuStatusDTO;
        }

        //addressNoSale true:地区限售，false:地区未限售
        Boolean addressNoSale = drugAvailableResponse.getAddressNoSale();
        if(addressNoSale != null && addressNoSale){
            logger.info("SubmitOrderPageServiceImpl-->isCanOpenRx userPin={},drugSkuId={},商品地区限售",userPin,drugSkuId);
            drugSkuStatusDTO.setWhetherRemind(true);
            drugSkuStatusDTO.setReason(remindDrugSkuConfigDTO.getUnavailableReason().get("addressNoSale").replace("{productName}",productName));
            drugSkuStatusDTO.setContinueOrNot(false);
            return drugSkuStatusDTO;
        }

        //suit true:是套装商品，false:非套装商品
        Boolean suit = drugAvailableResponse.getSuit();
        if(suit != null && suit){
            logger.info("SubmitOrderPageServiceImpl-->isCanOpenRx userPin={},drugSkuId={},商品是套装商品",userPin,drugSkuId);
            drugSkuStatusDTO.setWhetherRemind(true);
            drugSkuStatusDTO.setReason(remindDrugSkuConfigDTO.getUnavailableReason().get("suit").replace("{productName}",productName));
            drugSkuStatusDTO.setContinueOrNot(false);
            return drugSkuStatusDTO;
        }

        //netHpChannel true:是互医渠道，false:非互医渠道
        Boolean netHpChannel = drugAvailableResponse.getNetHpChannel();
        if(netHpChannel != null && !netHpChannel){
            logger.info("SubmitOrderPageServiceImpl-->isCanOpenRx userPin={},drugSkuId={},商品是非互医渠道",userPin,drugSkuId);
            drugSkuStatusDTO.setWhetherRemind(true);
            drugSkuStatusDTO.setReason(remindDrugSkuConfigDTO.getUnavailableReason().get("netHpChannel").replace("{productName}",productName));
            drugSkuStatusDTO.setContinueOrNot(false);
            return drugSkuStatusDTO;
        }
        drugSkuStatusDTO.setContinueOrNot(true);
        return drugSkuStatusDTO;
    }

    /**
     * 获取是否可开方信息
     * @param userPin
     * @param drugSkuId
     * @param remindDrugSkuConfigDTO
     * @return
     */
    public Map<Long, DrugAvailableResponse> getSkuCanOpenRxDetail(String userPin, Long drugSkuId, RemindDrugSkuConfigDTO remindDrugSkuConfigDTO){
        //获取用户默认地址
        AddressRequestDto userDefaultAddress = getUserDefaultAddress(userPin, remindDrugSkuConfigDTO);

        List<SkuInfoDto> list = new ArrayList<>();
        SkuInfoDto skuInfoDto = new SkuInfoDto();
        skuInfoDto.setSkuId(drugSkuId+"");
        skuInfoDto.setCount(1);
        list.add(skuInfoDto);
        Map<Long, DrugAvailableResponse> drugAvailableResponseMap = nethpPrescriptDrugQueryExportRpc.queryDrugsAvailability(userPin, list, userDefaultAddress);
        return drugAvailableResponseMap;
    }

    /**
     * 获取用户默认地址
     * @param userPin
     * @return
     */
    public AddressRequestDto getUserDefaultAddress(String userPin, RemindDrugSkuConfigDTO remindDrugSkuConfigDTO){
        AddressRequestDto addressRequestDto = new AddressRequestDto();
        if(remindDrugSkuConfigDTO.getCheckUserDefaultAddress() != null && !remindDrugSkuConfigDTO.getCheckUserDefaultAddress()){
            return addressRequestDto;
        }

        List<AddressInfoDTO> addressInfoDTOS = addressInfoExportRpc.queryAddressList(userPin);
        if(CollectionUtil.isEmpty(addressInfoDTOS)){
            return addressRequestDto;
        }

        for(AddressInfoDTO addressInfoDTO:addressInfoDTOS){
            if(addressInfoDTO.isAddressDefault()){
                addressRequestDto.setProvinceId(addressInfoDTO.getProvinceId());
                addressRequestDto.setCityId(addressInfoDTO.getCityId());
                addressRequestDto.setCountyId(addressInfoDTO.getCountyId());
                addressRequestDto.setTownId(addressInfoDTO.getTownId());
                return addressRequestDto;
            }
        }
        return addressRequestDto;
    }

    /**
     * 设置drugSku name
     * @param remindDrugSkuRxParam
     * @param remindDrugSkuConfigDTO
     */
    public void setDrugSkuName(RemindDrugSkuRxParam remindDrugSkuRxParam,RemindDrugSkuConfigDTO remindDrugSkuConfigDTO){

        SkuInfoVO skuInfoVO = productInfoRpc.getSkuInfoVO(remindDrugSkuRxParam.getDrugSkuId()+"");
        if(skuInfoVO == null){
            logger.info("IsCanOpenRxImpl-->checkRule skuInfoVO is null");
            remindDrugSkuConfigDTO.setDrugSkuName("");
            remindDrugSkuConfigDTO.setProductName("");
        }else {
            logger.info("IsCanOpenRxImpl-->checkRule skuInfoVO is not null");
            remindDrugSkuConfigDTO.setDrugSkuName(skuInfoVO.getSkuName());
            remindDrugSkuConfigDTO.setProductName(skuInfoVO.getProductName());
        }
    }
}
