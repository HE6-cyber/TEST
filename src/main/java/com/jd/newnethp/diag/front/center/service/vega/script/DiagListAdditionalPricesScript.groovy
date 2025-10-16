package com.jd.newnethp.diag.front.center.service.vega.script

import com.jd.fastjson.JSONArray
import com.jd.fastjson.JSONObject
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.BeanConfig
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.ump.profiler.CallerInfo
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;

/**
 * 问诊单列表组件：夜间加费信息
 * @author zhangyafeng1
 * @date 2023-09-07 23:18
 */
class DiagListAdditionalPricesScript extends SingletonScript{
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(DiagListAdditionalPricesScript.class);
    private static final String NIGHT_ADDITIONAL_PRICES_TYPE = "night";

    @Override
    Object run(Binding binding) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("ListDataProcess.diagList.DiagListAdditionalPricesScript");
        logger.info("DiagListAdditionalPricesScript#process|执行faas组件");
        try {
            String queryBean = (String) binding.getVariable("queryBean");
            BeanConfig beanConfig = (BeanConfig) binding.getVariable("beanConfig");
            ListBaseContext context = (ListBaseContext) binding.getVariable("context");
            logger.info("DiagListAdditionalPricesScript#process -> queryBean={}, beanConfig={}, context={}", queryBean, JsonUtil.toJSONString(beanConfig), JsonUtil.toJSONString(context));
            Map<String, QueryDiagListDTO> queryDataMap = (Map<String, QueryDiagListDTO>) context.getQueryResultData().get(queryBean);
            List<DiagOrderListItemResult> processDataList = (List<DiagOrderListItemResult>) context.getProcessResultData().get(queryBean);
            if (MapUtils.isEmpty(queryDataMap) || CollectionUtil.isEmpty(processDataList)) {
                return;
            }
            for (DiagOrderListItemResult item : processDataList) {
                QueryDiagListDTO queryDiagListDTO = queryDataMap.get(item.getDiagId() + "");
                if (Objects.nonNull(queryDiagListDTO)) {
                    String businessData = queryDiagListDTO.getBusinessData();
                    if (StringUtil.isNotBlank(businessData)) {
                        JSONObject businessDataJson = JsonUtil.parseObject(businessData);
                        JSONArray additionalPricesInfoArray = businessDataJson.getJSONArray("additionalPricesInfo");
                        if (CollectionUtil.isNotEmpty(additionalPricesInfoArray)) {
                            for (int i = 0; i < additionalPricesInfoArray.size(); i++) {
                                JSONObject additionalPricesInfo = additionalPricesInfoArray.getJSONObject(i);
                                // 判断加费类型是夜间加费
                                if (Objects.equals(NIGHT_ADDITIONAL_PRICES_TYPE, additionalPricesInfo.getString("type"))) {
                                    // 构造文案
                                    String copywrite = new StringBuilder("(含夜间服务费¥").append(additionalPricesInfo.getString("price")).append(")").toString();
                                    // 放入出参对象
                                    item.getExtendInfo().put("nightAdditonalPricesCopywrite", copywrite);
                                    // 停止循环，处理下一单
                                    break;
                                }
                            }
                        }
                    } else {
                        logger.info("DiagListAdditionalPricesScript#process -> orderId:{},没有businessData", queryDiagListDTO.getOrderId());
                    }
                }

//                buildStyleInfo(item, queryDataMap.get(item.getDiagId() + ""));
            }
            logger.debug("DiagListAdditionalPricesScript#process -> return context={}", JsonUtil.toJSONString(context.getProcessResultData()));
        } catch (Throwable t) {
            UmpUtil.getInstance().error(callerInfo);
            throw t;
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }
}
