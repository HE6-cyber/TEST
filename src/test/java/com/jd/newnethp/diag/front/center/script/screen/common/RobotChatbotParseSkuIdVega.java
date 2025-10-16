package com.jd.newnethp.diag.front.center.script.screen.common;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

/**
 * RobotChatbotParseSkuIdVega
 * 获取skuId
 * @author anyongcong
 * @date 2025/9/8
 */
public class RobotChatbotParseSkuIdVega extends SingletonScript {

    @Autowired
    private DiagDetailInfoRpc diagDetailInfoRpc;

    @Override
    public Object run(Binding binding) {
        JSONObject result = new JSONObject();
        try {
            logger.info("RobotChatbotParseSkuIdVega -> run:{}", JsonUtil.toJSONString(binding));
            ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
            String skuId = buildDrugskuId(screenItemInfo);
            result.put("data", skuId);
            return result;
        }catch (Throwable throwable) {
            logger.error("RobotChatbotParseSkuIdVega.获取skuId.error", throwable);
            result.put("data", null);
            return result;
        }
    }

    private String buildDrugskuId(ScreenItemInfo screenItemInfo) {
        String skuId = ScreenRecordUtil.getStringValueFromExtInfo(screenItemInfo.getRecordExtInfo(), "drugskuId");
        if (Objects.isNull(skuId)) {
            //如果url中有订单，取diagId，查询订单中的skuId
            String url = ScreenRecordUtil.getStringValueFromExtInfo(screenItemInfo.getRecordExtInfo(), "url");
            if (StringUtil.isNotEmpty(url)) {
                String diagIdStr = HttpUtil.getParamFromUrl(url, "diagId");
                if (StringUtil.isNotEmpty(diagIdStr)) {
                    DiagInfoDTO diagInfoDTO = diagDetailInfoRpc.queryDiagInfoByDiagId(screenItemInfo.getPin(), Long.parseLong(diagIdStr));
                    if (Objects.nonNull(diagInfoDTO) && StringUtil.isNotEmpty(diagInfoDTO.getBusinessData())) {
                        JSONObject businessData = JsonUtil.parseObject(diagInfoDTO.getBusinessData());
                        if (Objects.nonNull(businessData) && businessData.containsKey("drugSkuInfos")) {
                            JSONArray drugSkuInfos = businessData.getJSONArray("drugSkuInfos");
                            if (CollectionUtil.isNotEmpty(drugSkuInfos)) {
                                //取第一个sku
                                JSONObject sku = (JSONObject) drugSkuInfos.get(0);
                                skuId = sku.getString("skuId");
                            }
                        }
                    }
                }
            }
        }
        return skuId;
    }
}
