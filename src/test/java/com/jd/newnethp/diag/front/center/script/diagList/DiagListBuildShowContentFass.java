//package com.jd.newnethp.diag.front.center.script.diagList;
//
//import com.alibaba.fastjson.JSONObject;
//import com.jd.medicine.base.common.util.CollectionUtil;
//import com.jd.medicine.base.common.util.JsonUtil;
//import com.jd.medicine.base.common.util.StringUtil;
//import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
//import com.jd.newnethp.diag.front.center.service.commonlist.constants.ShowContentKeyEnum;
//import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
//import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.BeanConfig;
//import com.jd.newnethp.diag.front.center.service.commonlist.util.ListDuccConfigManager;
//import com.jd.newnethp.diag.front.center.service.commonlist.util.contentreplacement.ContentReplaceUtil;
//import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
//import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
//import groovy.lang.Binding;
//import org.apache.commons.collections.MapUtils;
//import org.springframework.beans.factory.annotation.Autowired;
//
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Map;
//import java.util.Objects;
//
///**
// * @author xuheng
// * @Classname diagListBuildShowContentFass  依赖DiagListBuildDoctorInfoFass
// * @Description 问诊单列表数据加工-构建展示内容
// * @Date 2024/12/4 下午7:58
// */
//public class DiagListBuildShowContentFass extends SingletonScript {
//
//    @Autowired
//    private ListDuccConfigManager listDuccConfigManager;
//
//    @Override
//    public Object run(Binding binding) {
//        String queryBean = (String) binding.getVariable("queryBean");
//        BeanConfig beanConfig = (BeanConfig) binding.getVariable("beanConfig");
//        ListBaseContext context = (ListBaseContext) binding.getVariable("context");
//        logger.info("diagList#process -> queryBean={}, beanConfig={}", queryBean, JsonUtil.toJSONString(beanConfig));
//        Map<String, QueryDiagListDTO> queryDataMap = (Map<String, QueryDiagListDTO>) context.getQueryResultData().get(queryBean);
//        List<DiagOrderListItemResult> processDataList = (List<DiagOrderListItemResult>) context.getProcessResultData().get(queryBean);
//        if (MapUtils.isEmpty(queryDataMap) || CollectionUtil.isEmpty(processDataList)) {
//            return null;
//        }
//        for (DiagOrderListItemResult item : processDataList) {
//            List<String> keys = new ArrayList<>();
//            List<String> values = new ArrayList<>();
//            List<JSONObject> showContentConfByBusinessScene = listDuccConfigManager.getShowContentConfByBusinessScene(ShowContentKeyEnum.DIAG_LIST.getPageSource(), Objects.nonNull(item.getBusinessScene()) ? item.getBusinessScene() + "" : "default");
//
//            if (CollectionUtil.isEmpty(showContentConfByBusinessScene)) {
//                showContentConfByBusinessScene = listDuccConfigManager.getShowContentConfByBusinessScene(ShowContentKeyEnum.DIAG_LIST.getPageSource(), "default");
//                if (Objects.isNull(showContentConfByBusinessScene)) {
//                    logger.info("diagListBuildShowContentFass#process -> showContentConfByBusinessScene is null, diagId={}", item.getDiagId());
//                    continue;
//                }
//            }
//
//            QueryDiagListDTO queryDiagListDTO = queryDataMap.get(item.getDiagId() + "");
//            JSONObject paramJsonObj = new JSONObject();
//            paramJsonObj.put("diagInfo", item);
//            paramJsonObj.put("businessData", JsonUtil.parseObject(queryDiagListDTO.getBusinessData()));
//            paramJsonObj.put("innerBusinessData", JsonUtil.parseObject(queryDiagListDTO.getInnerBusinessData()));
//            //默认为医生
//            paramJsonObj.put("professionType", item.getProfessionType() == null ? 1 : item.getProfessionType());
//            for (JSONObject config : showContentConfByBusinessScene) {
//                String value = ContentReplaceUtil.getReplaceCompletedContent(config.getString("value"), paramJsonObj.toJSONString());
//                // key也可解析采用表达式的方式
//                if(config.getString("key").contains("TernaryExpression")){
//                    String key = ContentReplaceUtil.getReplaceCompletedContent(config.getString("key"), paramJsonObj.toJSONString());
//                    keys.add(key);
//                }else{
//                    keys.add(config.getString("key"));
//                    if (StringUtil.isBlank(value)) {
//                        keys.clear();
//                        values.clear();
//                        showContentConfByBusinessScene = listDuccConfigManager.getShowContentConfByBusinessScene(ShowContentKeyEnum.DIAG_LIST.getPageSource(), "default");
//                        for (JSONObject jsonObject : showContentConfByBusinessScene) {
//                            keys.add(jsonObject.getString("key"));
//                            values.add(ContentReplaceUtil.getReplaceCompletedContent(jsonObject.getString("value"), paramJsonObj.toJSONString()));
//                        }
//                        break;
//                    }
//                }
//                values.add(value);
//            }
//
//            item.setKeys(keys);
//            item.setValues(values);
//        logger.info("diagListBuildShowContentFass#process -> return orderId={},keys={},values={}", item.getOrderId(),JsonUtil.toJSONString(keys), JsonUtil.toJSONString(values));
//        }
//        return null;
//    }
//}
