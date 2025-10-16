package com.jd.newnethp.diag.front.center.service.patient.advice.impl;

import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.AdviceConfigEnumCollection;
import com.jd.newnethp.diag.front.center.service.patient.advice.AdviceConfigService;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SkuInfoVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.ProductInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.AdviceConfigQueryExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceCardDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceMaterialDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceParamDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 商品推荐配置接口实现类
 *
 * @author zhangyafeng1
 * @date 2022-10-18 01:29
 */
@Service
public class AdviceConfigServiceImpl implements AdviceConfigService {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(AdviceConfigServiceImpl.class);

    @Autowired
    private AdviceConfigQueryExportRpc adviceConfigQueryExportRpc;
    @Resource
    private DuccUtil duccUtil;
    @Autowired
    private ProductInfoRpc productInfoRpc;

    /**
     * 查询咚咚客服转接插件信息
     *
     * @param drugskuId
     * @param pageFrom
     * @return
     */
    @Override
    public  List<Map<String, Object>> queryDdKeFuTransferPlugin(String drugskuId, String pageFrom) {
        List<Map<String, Object>> result = new ArrayList<>();
        //渠道处理
        String json = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PAGE_AND_CHANNEL_MAPPING);
        Map<String,Integer> map = JsonUtil.parseObject(json,new TypeReference<Map<String,Integer>>(){});
        // channel = -1 是无渠道的业务
        //获取非医配置位，可能没有pageFrom，默认是：商详问医生  渠道就是1
        Integer channel = 1;
        if (Objects.nonNull(pageFrom)) {
            channel = map.get(pageFrom);
            //如果有pageFrom，但是pageFrom映射不到任何渠道，说明是没有渠道，兜底到-1
            channel =  channel == null ? -1 : channel;
        }
        SkuInfoVO skuInfoVO = productInfoRpc.getSkuInfoVO(drugskuId);
        Integer goodsType = productInfoRpc.getGoodsType(Long.valueOf(drugskuId));
        List<AdviceParamDTO> adviceParamDTOS = Lists.newArrayList();
        this.getAdviceParams(skuInfoVO, adviceParamDTOS, channel);
        List<AdviceAssociateDTO> adviceAssociateDTOS = adviceConfigQueryExportRpc.queryAdviceByMaterial(adviceParamDTOS);
        if(CollectionUtil.isEmpty(adviceAssociateDTOS)){
            return result;
        }
        // configType优先级 1>2>3 (sku>店铺>类目)
        adviceAssociateDTOS = adviceAssociateDTOS.stream().sorted(Comparator.comparing(AdviceAssociateDTO::getConfigType)).collect(Collectors.toList());
        AdviceAssociateDTO associateDTO = adviceAssociateDTOS.get(0);
        if(!checkConfig(associateDTO,goodsType)){
            return result;
        }
        Optional<AdviceCardDTO> first = associateDTO.getCardList().stream().filter(e -> Objects.equals(e.getCardType(), AdviceConfigEnumCollection.CardTypeEnum.DONGDONG_KEFU_TRANSFER_PLUGIN.getType())).findFirst();
        associateHandle(result, first);
        Optional<AdviceCardDTO> firstCardType = associateDTO.getCardList().stream().filter(e -> Objects.equals(e.getCardType(), AdviceConfigEnumCollection.CardTypeEnum.DONGDONG_KEFU_TRANSFER_DOCTOR_PLUGIN.getType())).findFirst();
        associateHandle(result, firstCardType);
        return result;
    }

    private boolean checkConfig(AdviceAssociateDTO adviceAssociateDTO, Integer goodsType) {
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
                        return false;
                    }
                    Optional<AdviceMaterialDTO> first = materialList.stream()
                            .filter(e -> Objects.equals(goodsType, e.getOperationType())).findFirst();
                    return first.isPresent();
                }
                return true;
            }
        } catch (Throwable t) {
            logger.error("AdviceConfigServiceImpl--> checkConfig is error", t);
        }
        return false;
    }


    private void associateHandle(List<Map<String, Object>> result, Optional<AdviceCardDTO> firstCardType) {
        if (firstCardType.isPresent()) {
            AdviceCardDTO adviceCardDTO = firstCardType.get();
            Map<String, Object> hashMap = new HashMap<>();
            hashMap.put("title", adviceCardDTO.getTitle());
            hashMap.put("subtitle", adviceCardDTO.getSubTitle());
            hashMap.put("cardType", adviceCardDTO.getCardType());
            result.add(hashMap);
        }
    }

    /**
     * 获取入参
     * @param skuInfoVO
     * @param list
     */
    private void getAdviceParams(SkuInfoVO skuInfoVO,List<AdviceParamDTO> list,Integer channel){
        AdviceParamDTO skuParamDTO = new AdviceParamDTO();
        skuParamDTO.setConfigType(1);
        skuParamDTO.setMaterial(skuInfoVO.getSkuId());
        skuParamDTO.setTenantId("JD8888");
        skuParamDTO.setChannel(channel);
        list.add(skuParamDTO);
        if(StringUtil.isNotBlank(skuInfoVO.getShopId())){
            AdviceParamDTO shopParamDTO = new AdviceParamDTO();
            shopParamDTO.setConfigType(2);
            shopParamDTO.setMaterial(skuInfoVO.getShopId());
            shopParamDTO.setTenantId("JD8888");
            shopParamDTO.setChannel(channel);
            list.add(shopParamDTO);
        }

        AdviceParamDTO categoryParamDTO = new AdviceParamDTO();
        categoryParamDTO.setConfigType(3);
        categoryParamDTO.setMaterial(String.valueOf(skuInfoVO.getCid()));
        categoryParamDTO.setTenantId("JD8888");
        categoryParamDTO.setChannel(channel);
        list.add(categoryParamDTO);
    }

}
