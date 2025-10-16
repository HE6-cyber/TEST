package com.jd.newnethp.diag.front.center.service.rpc.product.impl;

import com.jd.lme.client.api.domain.common.LmeClientInfo;
import com.jd.lme.client.api.domain.read.request.LmeChannel;
import com.jd.lme.client.api.domain.read.response.LabelResult;
import com.jd.lme.client.api.jsf.read.LmeLabelReadApi;
import com.jd.lme.global.enums.LmeSkuEnum;
import com.jd.lme.global.enums.LmeUserEnum;
import com.jd.lme.global.rpc.LmeApiResult;
import com.jd.lme.shared.enums.dict.LmeSideEnum;
import com.jd.lme.shared.enums.dict.LmeSiteEnum;
import com.jd.lme.shared.enums.dict.LmeTerminalEnum;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.product.LmeLabelReadApiRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class LmeLabelReadApiRpcImpl implements LmeLabelReadApiRpc {

    @Autowired
    private LmeLabelReadApi lmeLabelReadApi;

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.product.impl.LmeLabelReadApiRpcImpl.listLabel", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Map<String, LabelResult> listLabel(String skuId, String userPin) {
        log.info("LmeLabelReadApiRpcImpl.listLabel skuId={}", skuId);
        try {
            LmeClientInfo clientInfo = new LmeClientInfo();
            LmeChannel lmeChannel = new LmeChannel();
            lmeChannel.setSide(LmeSideEnum.HOME.getCode());
            lmeChannel.setSite(LmeSiteEnum.JD_COM.getCode());
            lmeChannel.setTerminal(LmeTerminalEnum.APP.getCode());

            Map<String, String> userMap = new HashMap<>();
            userMap.put(LmeUserEnum.userPin.name(), userPin);

            Map<String, String> areaMap = new HashMap<>();

            List<Map<String, String>> skuList = new ArrayList<>();
            Map<String, String> skuMap = new HashMap<>();
            skuMap.put(LmeSkuEnum.skuId.name(), skuId);
            skuList.add(skuMap);
            LmeApiResult<Map<String, Map<String, LabelResult>>> mapLmeApiResult = lmeLabelReadApi.listLabelV3(clientInfo, lmeChannel, userMap, areaMap, skuList);
            log.info("LmeLabelReadApiRpcImpl.listLabel result={}", JsonUtil.toJSONString(mapLmeApiResult));
            if (mapLmeApiResult.isSuccess()) {
                return mapLmeApiResult.getData().get(skuId);
            }
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        } catch (Exception e) {
            log.error("LmeLabelReadApiRpcImpl.listLabel ex", e);
            throw new RuntimeException(e);
        }
    }
}
