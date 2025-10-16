//package com.jd.newnethp.diag.front.center.script.diagList;
//
//import com.alibaba.fastjson.JSONObject;
//import com.jd.medicine.base.common.util.CollectionUtil;
//import com.jd.medicine.base.common.util.JsonUtil;
//import com.jd.medicine.base.common.util.StringUtil;
//import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
//import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
//import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.BeanConfig;
//import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
//import com.jd.newnethp.trade.center.export.core.enums.PayStatusEnum;
//import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
//import groovy.lang.Binding;
//import org.apache.commons.collections.MapUtils;
//import org.springframework.beans.factory.annotation.Value;
//
//import java.util.List;
//import java.util.Map;
//import java.util.Objects;
//
///**
// * @author xuheng
// * @Classname DiagListBuildzhunshibao
// * @Description 问诊单列表-准时保信息
// * @Date 2024/11/19 下午3:24
// */
//public class DiagListBuildzhunshibaoFass extends SingletonScript {
//    @Value('${ducc-env}')
//    private String env;
//    @Override
//    public Object run(Binding binding) {
//        try {
//            String queryBean = (String) binding.getVariable("queryBean");
//            BeanConfig beanConfig = (BeanConfig) binding.getVariable("beanConfig");
//            ListBaseContext context = (ListBaseContext) binding.getVariable("context");
//            logger.info("DiagListBuildzhunshibaoFass#process -> queryBean={}, beanConfig={}", queryBean, JsonUtil.toJSONString(beanConfig));
//            Map<String, QueryDiagListDTO> queryDataMap = (Map<String, QueryDiagListDTO>) context.getQueryResultData().get(queryBean);
//            List<DiagOrderListItemResult> processDataList = (List<DiagOrderListItemResult>) context.getProcessResultData().get(queryBean);
//            if (MapUtils.isEmpty(queryDataMap) || CollectionUtil.isEmpty(processDataList)) {
//                return null;
//            }
//            for (DiagOrderListItemResult item : processDataList) {
//                buildzhunshibaoInfo(item, queryDataMap.get(item.getDiagId() + ""));
//            }
//        } catch (Throwable e){
//        }
//        return null;
//    }
//
//    private void buildzhunshibaoInfo(DiagOrderListItemResult item, QueryDiagListDTO queryDiagListDTO) {
//        if (item == null || queryDiagListDTO == null){
//            return;
//        }
//        //准时保-权益介绍页
//        String jumpUrl = "https://pro.m.jd.com/mall/active/BU7FEWvhhysMD6pMM5AbZqmW2kF/index.html?showhead=no";
//        if (!PayStatusEnum.WAIT_PAY.getPayStatus().equals(queryDiagListDTO.getPayStatus())){
//            //准时保-权益页
//            jumpUrl = "https://laputa.jd.com/hourlyCarevxfly/pages/index/index?diagId="+queryDiagListDTO.getPlatformDiagId();
//            if(Objects.equals(env, "yfb")){
//                jumpUrl = "https://laputa-yf.jd.com/hourlyCarevxfly/pages/index/index?diagId="+queryDiagListDTO.getPlatformDiagId();
//            }
//        }
////        logger.info("adkajshdkjaskja={}->{}",queryDiagListDTO.getOrderId(),JsonUtil.toJSONString(queryDiagListDTO.getInnerBusinessDataInfo()));
//        String innerBusinessData = queryDiagListDTO.getInnerBusinessData();
//        if (StringUtil.isBlank(innerBusinessData)){
//            return;
//        }
//        JSONObject jsonObject = JsonUtil.parseObject(innerBusinessData);
//        if (!jsonObject.containsKey("insuranceDataList")){
//            return;
//        }
//        List<JSONObject> insuranceDataList = jsonObject.getJSONArray("insuranceDataList").toJavaList(JSONObject.class);
//        if (CollectionUtil.isEmpty(insuranceDataList)){
//            return;
//        }
//        boolean zhunshibao = insuranceDataList.stream()
//                .anyMatch(data -> "timelyShield".equals(data.getString("policyTypeId")));
//        if (zhunshibao){
//            Map<String, String> extendInfo = item.getExtendInfo();
//            extendInfo.put("serviceInsurance","{\"icon\":\"https://img10.360buyimg.com/imagetools/jfs/t1/218489/7/50018/4481/674eb982Fe067e3d4/cac7ea90b569ed01.png\",\"text\":\"保障准时接诊，超时可获赔付\",\"jumpUrl\":\""+jumpUrl+"\",\"jumpIcon\":\"https://img14.360buyimg.com/imagetools/jfs/t1/222199/19/48453/368/673d9d6fFd9bf6792/0ac0404453ffcbdf.png\"}");
//        }
//    }
//}
