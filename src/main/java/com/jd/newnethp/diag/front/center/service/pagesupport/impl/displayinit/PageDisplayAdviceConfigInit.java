package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.jd.health.management.platform.employee.export.dto.RightItemRecordDTO;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.TenantTypeRelationEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayHandle;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.AdviceConfigEnumCollection;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SkuInfoVO;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.RightItemRecordExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.AdviceConfigQueryExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceCardDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceMaterialDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceParamDTO;
import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 非医配置查询
 *
 * 非医配置位
 * @author zhangkai317
 * @date 2022年06月20日
 */
@Component("pageDisplayAdviceConfigInit")
public class PageDisplayAdviceConfigInit implements PageDisplayInitData {

    /**
     * logger
     */
    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private AdviceConfigQueryExportRpc adviceConfigQueryExportRpc;


    @Autowired
    private RightItemRecordExportServiceRpc rightItemRecordExportServiceRpc;

    @Resource
    private DuccUtil duccUtil;
    @Autowired
    private PageDisplayHandle pageDisplayHandle;

    @Override
    public void initData(PageDisplayContext pageDisplayContext) {

        Long beneficialId = (Long) pageDisplayContext.getParamMap().get("beneficialId");

        Integer configType = (Integer) pageDisplayContext.getParamMap().get("configType");
        Object pageFrom = pageDisplayContext.getParamMap().get("pageFrom");
        //如果 configId 不为空，说明已经调用过二合一接口，兑换出configId了，不用再执行查询配置的逻辑
        Object configId = pageDisplayContext.getParamMap().get("configId");
        if (Objects.nonNull(configId)){
            return;
        }
        //商家id
        Object yjsVenderId = pageDisplayContext.getParamMap().get("yjsVenderId");
        /**
         * 店铺id
         */
        Object storeId = pageDisplayContext.getParamMap().get("storeId");
        String userPin = pageDisplayContext.getUserPin();
        Integer channel = getChannel(pageFrom);
        List<Integer> shopChannelList = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.SHOP_CHANNEL_CONFIG_LIST ,Integer.class);
        // O2O门详、健康店铺等 渠道比较 特殊  参数不是sku 而是商家id
        if (shopChannelList.contains(channel) && (Objects.nonNull(yjsVenderId) || Objects.nonNull(storeId))){
            String material = Objects.nonNull(yjsVenderId)? yjsVenderId.toString() : storeId.toString();
            AdviceAssociateDTO adviceAssociateDTO =  buildShopConfig(material,channel,userPin);
            pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_ADVICE_CONFIG, adviceAssociateDTO);
            return;
        }
        if (configType != null && beneficialId != null && Objects.equals(configType, 8)) {

            RightItemRecordDTO rightItemRecordDTO = rightItemRecordExportServiceRpc
                    .queryRightItemRecordInfo(pageDisplayContext.getUserPin(), beneficialId);

            Long materialId = rightItemRecordDTO.getBusinessRightItemId();

            //【我的服务页】【订单详情页】【权益按钮】点击 去使用按权益ID查

            AdviceParamDTO adviceParam = this.getBeneficialAdviceParam(materialId, configType);
            adviceParam.setPin(pageDisplayContext.getUserPin());
            adviceParam.setChannel(channel);
            AdviceAssociateDTO adviceAssociateDTO = adviceConfigQueryExportRpc.singleQueryAdviceByMaterial(adviceParam);

            if (adviceAssociateDTO == null) {
                return;
            }

            if (!this.checkEffectiveTimeAndUseStatus(adviceAssociateDTO)) {
                return;
            }

            pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_ADVICE_CONFIG, adviceAssociateDTO);

            return;
        }

        SkuInfoVO skuInfoVO = pageDisplayContext.find(PageDisplayConstant.CONTEXT_PARAM_SKU_INFO, SkuInfoVO.class);
        Integer goodsType = pageDisplayContext.find(PageDisplayConstant.CONTEXT_PARAM_SKU_GOODS_TYPE, Integer.class);
        if (Objects.isNull(goodsType)){
            if (pageDisplayContext.getParamMap().get("goodsType") != null){
                goodsType = Integer.valueOf(pageDisplayContext.getParamMap().get("goodsType").toString());
            }
        }

        Object shopId = pageDisplayContext.getParamMap().get("shopId");
        Object cid = pageDisplayContext.getParamMap().get("cid");
        Object drugskuIdObject = pageDisplayContext.getParamMap().get("drugskuId");

        if (skuInfoVO == null && (Objects.isNull(shopId) || Objects.isNull(cid) )){
            logger.info("PageDisplayAdviceConfigInit->initData|skuInfoVO is null or shopId/cid is null");
            return;
        }
        String cardType = (String) pageDisplayContext.getParamMap().get("cardType");
        Integer cardTypeInt = StringUtil.isBlank(cardType) ? null : Integer.valueOf(cardType);

        List<AdviceParamDTO> adviceParamDTOS = Lists.newArrayList();
        if (skuInfoVO != null){
            this.getAdviceParams(skuInfoVO, adviceParamDTOS, channel,pageDisplayContext.getUserPin());
        }else {
            this.buildAdviceParams(drugskuIdObject.toString(),shopId.toString(),cid.toString(), adviceParamDTOS, channel,pageDisplayContext.getUserPin());
        }
        List<AdviceAssociateDTO> adviceAssociateDTOS = adviceConfigQueryExportRpc
                .queryAdviceByMaterial(adviceParamDTOS);
        JSONObject supplementConfig = pageDisplayHandle.getSupplementJsonConfig(PageDisplayConstant.SUPPLEMENT_CONFIG_SUFFIX_NO_DOCTOR);
        Set<String> customerServicePageFromSet = supplementConfig.getObject("customerServicePageFrom",new TypeReference<Set<String>>(){});
        if (CollectionUtil.isNotEmpty(adviceAssociateDTOS)) {
            adviceAssociateDTOS = adviceAssociateDTOS.stream()
                    .sorted(Comparator.comparing(AdviceAssociateDTO::getConfigType)).collect(Collectors.toList());
            for (AdviceAssociateDTO adviceAssociateDTO : adviceAssociateDTOS) {
                if (Objects.nonNull(adviceAssociateDTO) && this
                        .checkConfig(adviceAssociateDTO, goodsType, pageDisplayContext)) {
                    List<AdviceCardDTO> cardList = adviceAssociateDTO.getCardList();
                    if (CollectionUtil.isNotEmpty(cardList)) {
                        cardList.sort(Comparator.comparing(AdviceCardDTO::getSort));
                        adviceAssociateDTO.setCardList(cardList);
                    }
                    if(CollectionUtil.isNotEmpty(customerServicePageFromSet) &&
                            customerServicePageFromSet.contains(String.valueOf(pageFrom)) &&
                            StringUtil.isNotBlank(cardType)){
                        if(Objects.equals(AdviceConfigEnumCollection.CardTypeEnum.DONGDONG_KEFU_TRANSFER_DOCTOR_CARD.getType(),cardTypeInt)){
                            adviceAssociateDTO.setConfigLocation(AdviceConfigEnumCollection.ConfigLocationEnum.DOCTOR.getType());
                        }else if (Objects.equals(AdviceConfigEnumCollection.CardTypeEnum.DONGDONG_KEFU_TRANSFER_CARD.getType(),cardTypeInt)){
                            adviceAssociateDTO.setConfigLocation(AdviceConfigEnumCollection.ConfigLocationEnum.NO_DOCTOR.getType());
                        }
                    }
                    pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_ADVICE_CONFIG, adviceAssociateDTO);
                    break;
                }
            }
        }
    }

    private AdviceAssociateDTO buildShopConfig(String material, Integer channel,String userPin) {
        AdviceParamDTO adviceParamDTO = new AdviceParamDTO();
        adviceParamDTO.setConfigType(2);
        adviceParamDTO.setMaterial(material);
        adviceParamDTO.setChannel(channel);
        adviceParamDTO.setPin(userPin);
        adviceParamDTO.setTenantId(TenantTypeRelationEnum.JD_JD.getCode());
        AdviceAssociateDTO adviceAssociateDTOS = adviceConfigQueryExportRpc
                .singleQueryAdviceByMaterial(adviceParamDTO);
        return  adviceAssociateDTOS;
    }

    /**
     * 渠道处理
     * @param pageFrom
     * @return
     */
    private Integer getChannel(Object pageFrom){
        //渠道处理
        String json = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PAGE_AND_CHANNEL_MAPPING,
                "{\"SkuDetailQA\":2,\"DrugDetail\":3}");
        Map<String, Integer> map = JsonUtil.parseObject(json, new TypeReference<Map<String, Integer>>() {
        });
        //获取非医配置位，可能没有pageFrom，默认是：商详问医生  渠道就是1
        Integer channel = 1;
        if (Objects.nonNull(pageFrom)) {
            channel = map.get(pageFrom);
            //如果有pageFrom，但是pageFrom映射不到任何渠道，说明是没有渠道，兜底到-1
            channel =  channel == null ? -1 : channel;
        }

        return  channel;
    }

    private boolean checkEffectiveTimeAndUseStatus(AdviceAssociateDTO adviceAssociateDTO) {
        Date now = new Date();
        if (now.after(adviceAssociateDTO.getStartTime())
                && now.before(adviceAssociateDTO.getEndTime())
                && AdviceConfigEnumCollection.UseStatusEnum.USE.getType()
                .equals(adviceAssociateDTO.getUseStatus())) {
            return true;
        }
        return false;
    }


    private AdviceParamDTO getBeneficialAdviceParam(Long beneficialId, Integer configType) {
        AdviceParamDTO adviceParamDTO = new AdviceParamDTO();
        adviceParamDTO.setTenantId(TenantTypeRelationEnum.JD_JD.getCode());
        adviceParamDTO.setMaterial(String.valueOf(beneficialId));
        adviceParamDTO.setConfigType(configType);
        return adviceParamDTO;
    }


    /**
     * 校验是否可用
     *
     * @param adviceAssociateDTO
     * @return
     */
    private boolean checkConfig(AdviceAssociateDTO adviceAssociateDTO, Integer goodsType,
            PageDisplayContext pageDisplayContext) {
        Date now = new Date();
        try {
            if (now.after(adviceAssociateDTO.getStartTime())
                    && now.before(adviceAssociateDTO.getEndTime())
                    && AdviceConfigEnumCollection.UseStatusEnum.USE.getType()
                    .equals(adviceAssociateDTO.getUseStatus())) {
                if (Objects.equals(AdviceConfigEnumCollection.ConfigType.CATEGORY.getType(),
                        adviceAssociateDTO.getConfigType())) {
                    List<AdviceMaterialDTO> materialList = adviceAssociateDTO.getMaterialList();
                    if (CollectionUtil.isEmpty(materialList)) {
                        Profiler.businessAlarm(UmpCustomKeyConstant.NONDOCTOR_CATEGORY_CONFIG_OPERATION_IS_NULL,
                                String.format("非医配置位类目类型,自营标记为空,pin:%s,configId:%d,logId:%s",
                                        pageDisplayContext.getUserPin(), adviceAssociateDTO.getConfigId(),
                                        MDC.get(SystemConstant.RX_LOGID)));
                        return false;
                    }
                    Optional<AdviceMaterialDTO> first = materialList.stream()
                            .filter(e -> Objects.equals(goodsType, e.getOperationType())).findFirst();
                    return first.isPresent();
                }
                return true;
            }
        } catch (Throwable t) {
            logger.error("PageDisplayAdviceConfigInit--> checkConfig is error", t);
        }
        return false;
    }

    /**
     * 获取入参
     *
     * @param skuInfoVO
     * @param list
     */
    private void getAdviceParams(SkuInfoVO skuInfoVO, List<AdviceParamDTO> list, Integer channel,String pin) {
        AdviceParamDTO skuParamDTO = new AdviceParamDTO();
        skuParamDTO.setConfigType(1);
        skuParamDTO.setMaterial(skuInfoVO.getSkuId());
        skuParamDTO.setTenantId("JD8888");
        skuParamDTO.setChannel(channel);
        skuParamDTO.setPin(pin);
        list.add(skuParamDTO);
        if (StringUtil.isNotBlank(skuInfoVO.getShopId())) {
            AdviceParamDTO shopParamDTO = new AdviceParamDTO();
            shopParamDTO.setConfigType(2);
            shopParamDTO.setMaterial(skuInfoVO.getShopId());
            shopParamDTO.setTenantId("JD8888");
            shopParamDTO.setChannel(channel);
            shopParamDTO.setPin(pin);
            list.add(shopParamDTO);
        }

        AdviceParamDTO categoryParamDTO = new AdviceParamDTO();
        categoryParamDTO.setConfigType(3);
        categoryParamDTO.setMaterial(String.valueOf(skuInfoVO.getCid()));
        categoryParamDTO.setTenantId("JD8888");
        categoryParamDTO.setChannel(channel);
        categoryParamDTO.setPin(pin);
        list.add(categoryParamDTO);
    }

    private void buildAdviceParams(String skuId,String shopId,String cid, List<AdviceParamDTO> list, Integer channel,String pin) {
        AdviceParamDTO skuParamDTO = new AdviceParamDTO();
        skuParamDTO.setConfigType(1);
        skuParamDTO.setMaterial(skuId);
        skuParamDTO.setTenantId("JD8888");
        skuParamDTO.setChannel(channel);
        skuParamDTO.setPin(pin);
        list.add(skuParamDTO);
        if (StringUtil.isNotBlank(shopId.toString())) {
            AdviceParamDTO shopParamDTO = new AdviceParamDTO();
            shopParamDTO.setConfigType(2);
            shopParamDTO.setMaterial(shopId.toString());
            shopParamDTO.setTenantId("JD8888");
            shopParamDTO.setChannel(channel);
            shopParamDTO.setPin(pin);
            list.add(shopParamDTO);
        }

        AdviceParamDTO categoryParamDTO = new AdviceParamDTO();
        categoryParamDTO.setConfigType(3);
        categoryParamDTO.setMaterial(String.valueOf(cid));
        categoryParamDTO.setTenantId("JD8888");
        categoryParamDTO.setChannel(channel);
        categoryParamDTO.setPin(pin);
        list.add(categoryParamDTO);
    }


}
