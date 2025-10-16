package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.rx.doctor.export.dto.RxDetailDTO;
import com.jd.nethp.rx.doctor.export.dto.RxInfoDTO;
import com.jd.nethp.rx.doctor.export.dto.RxSkuDTO;
import com.jd.nethp.rx.doctor.export.param.RxInfoParam;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.RxCenterDoctorExportServiceRpc;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


/**
 * 处方卡片 - 处方单数据初始化接口
 *
 * @author shizhanwei3
 * @data 2021年11月02日
 */
@Slf4j
@Service("pageSupportRxOrderInit")
public class PageSupportRxOrderInitServiceImpl implements PageSupportInitData {

    @Resource
    private RxCenterDoctorExportServiceRpc rxCenterDoctorExportServiceRpc;


    @Override
    public void initData(PageSupportContext pageSupportContext) {
        Map<String, Object> paramMap = pageSupportContext.getParamMap();
        Object rxIdObj = paramMap.get("rxId");
        Boolean isXnztBoolean = false;
        Boolean isShadowSkuBoolean = false;
        pageSupportContext.put(PageSupportConstant.IS_SUIT_NUM, false);
        StringBuffer skuIdString = new StringBuffer();
        if (ObjectUtils.isEmpty(rxIdObj)) {
            return;
        }
        Long rxId = Long.valueOf(rxIdObj.toString());
        RxInfoParam rxInfoParam = new RxInfoParam();
        rxInfoParam.setRxId(rxId);
        List<RxDetailDTO> rxDetailDTOS = rxCenterDoctorExportServiceRpc.listRxInfoByRxId(rxInfoParam);
        if(CollectionUtil.isEmpty(rxDetailDTOS)){
            return;
        }
        RxInfoDTO rxInfoDTO = null;
        List<RxSkuDTO> skuList =new ArrayList<>();
        for (RxDetailDTO rxDetailDTO : rxDetailDTOS) {
            if(rxDetailDTO.getRxInfoDTO().getRxId().equals(rxId)){
                 rxInfoDTO = rxDetailDTO.getRxInfoDTO();
             }
            if(CollectionUtil.isNotEmpty(rxDetailDTO.getRxSkuDTOS())) {
                skuList.addAll(rxDetailDTO.getRxSkuDTOS());
            }
        }
        if(rxInfoDTO == null){
            return;
        }
        JSONObject rxInnerBusinessJson = JSONObject.parseObject(rxInfoDTO.getInnerBusinessData());
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_PRESCRIPTION_INFO, rxInfoDTO);
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_RX_BUSINESS_DATA, JSONObject.parseObject(rxInfoDTO.getBusinessData()));
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_RX_INNER_BUSINESS_DATA, rxInnerBusinessJson);
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_RX_TERMINAL, paramMap.get("terminal"));
        if(rxInnerBusinessJson == null || rxInnerBusinessJson.getInteger("businessScene") == null){
            return;
        }
        Integer businessScene = rxInnerBusinessJson.getInteger("businessScene");
        //如果场景值是215时，表明就是一单一品，不能依赖RxSkuDTO信息了（215一个处方会有很多中药，但是是同一个skuid），并且skuid和buynum从
        //rxInfoDTO 里面 innerBusinessData  的 tcmRx   封装了 中药相关的字段  amount 是购买的数量  skuId  是当前中药经典方的skuid
        if(businessScene == 215){
            JSONObject tcmRx = rxInnerBusinessJson.getJSONObject("tcmRx");
            if(tcmRx != null){
                Integer amount = tcmRx.getInteger("amount");
                Long skuId = tcmRx.getLong("skuId");
                pageSupportContext.put(PageSupportConstant.RCONTEXT_PARAM_X_SKU_BUYNUM, amount);
                pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_BUYY_SKUID, skuId);
                skuIdString.append(skuId);
            }
            pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_RX_SKU_COUNT, 1);
        }
        if(CollectionUtil.isNotEmpty(skuList) && businessScene != 215) {
            if(skuList.size() == 1){
                RxSkuDTO rxSkuDTO = skuList.get(0);
                //只有一单一品商品可以跳转结算页，才展示立即购买按钮
                pageSupportContext.put(PageSupportConstant.RCONTEXT_PARAM_X_SKU_BUYNUM, rxSkuDTO.getBuyNum());
                pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_BUYY_SKUID, rxSkuDTO.getSkuId());
            }
            for (RxSkuDTO rxSkuDTO: skuList) {
                skuIdString.append(rxSkuDTO.getSkuId()).append("#");
                String rxSkuDTOBusinessData = rxSkuDTO.getBusinessData();
                if(StringUtil.isBlank(rxSkuDTOBusinessData)){
                    continue;
                }
                JSONObject skuBusinessDataJson = JsonUtil.parseObject(rxSkuDTOBusinessData);
                JSONObject specialMarkJson = JsonUtil.parseObject(skuBusinessDataJson.getString("specialMark"));
                if(specialMarkJson == null  || specialMarkJson.isEmpty()){
                    continue;
                }
                Object suitNum = specialMarkJson.get("suitNum");
                if(suitNum != null){
                    pageSupportContext.put(PageSupportConstant.IS_SUIT_NUM, true);
                }
                Integer isXnzt = specialMarkJson.getInteger("isXnzt");
                //只要有一个虚拟组套的sku，整个就标识虚拟组套
                if(!isXnztBoolean && isXnzt != null && isXnzt == 1){
                    isXnztBoolean = true;
                    Long xnztSkuId = skuBusinessDataJson.getLong("xnztSkuId");
                    //虚拟组套SKUID去JSON里的数据
                    pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_BUYY_SKUID, xnztSkuId);
                }
                Object isShadowSku = specialMarkJson.get("isShadowSku");
                //只要有一个影子sku，整个就标识影子sku
                if(!isShadowSkuBoolean && isShadowSku != null){
                    isShadowSkuBoolean = true;
                    Long virtualSkuId = skuBusinessDataJson.getLong("virtualSkuId");
                    //影子SKUID去JSON里的数据
                    pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_BUYY_SKUID, virtualSkuId);
                }
            }
            if (skuIdString.length() > 0) {
                skuIdString.deleteCharAt(skuIdString.length() - 1);
            }
            pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_RX_SKU_COUNT, skuList.size());
        }
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_RX_SKUID_LIST, skuIdString.toString());
        pageSupportContext.put(PageSupportConstant.IS_SHADOW_SKU, isShadowSkuBoolean);
        pageSupportContext.put(PageSupportConstant.ISXNZT, isXnztBoolean);
    }
}
