package com.jd.newnethp.diag.front.center.script;

import com.google.common.collect.Lists;
import com.alibaba.fastjson.JSONObject;
import com.googlecode.aviator.AviatorEvaluator;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.domain.QueryAppendDoctorDiagInfoParam;
import com.jd.newnethp.diag.front.center.service.businesssource.BusinessSourceService;
import com.jd.newnethp.diag.front.center.service.businesssource.dto.QueryBusinessSourceMappingInfoParam;
import com.jd.newnethp.diag.front.center.service.patient.order.OrderListService;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DoctorPatientExportRpc;
import com.jd.newnethp.trade.center.export.core.enums.DiagTypeEnum;
import com.jd.newnethp.trade.center.identify.export.param.QueryDoctorPatientDiagParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.ObjectUtils;

import java.util.*;

/**
 * 查询进行中或待接诊的问诊单
 *
 * @author zhangyafeng1
 * @date 2024-03-27 01:39
 */
public class FrontFassQueryMultipleOrderByPatientAndDoctorScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassQueryMultipleOrderByPatientAndDoctorScript.class);
    private static final String WAIT_TO_PAY = "81";
    private static final String PAYED = "82";
    // 未结束订单
    private static final Integer UNFINISH_ORDER = 3;

    @Autowired
    private DoctorPatientExportRpc doctorPatientExportRpc;
    @Autowired
    private BusinessSourceService businessSourceService;

    @Autowired
    private OrderListService orderListService;

    @Value('${spring.profiles.active}')
    private String env;

    @Override
    public Object run(Binding binding) {
        String pin = (String) binding.getVariable("pin");
        // 获取业务来源
        String businessSource = (String) binding.getVariable("businessSource");
        Object doctorIdObj = binding.getVariable("doctorId");

        //返参字典
        HashMap<String,Object> result = new HashMap<>();
        if (Objects.isNull(doctorIdObj) || StringUtil.isBlank(pin)) {
            //医生id为空，返回false
            result.put("multipleOrderType",2);
            return result;
        }

        Long doctorId = null;
        if (doctorIdObj instanceof String) {
            doctorId = Long.valueOf((String) doctorIdObj);
        } else {
            doctorId = (Long) doctorIdObj;
        }

        logger.info("FrontFassQueryMultipleOrderByPatientAndDoctorScript->run->pin:{}, businessSource:{}, doctorId:{}, env:{}", pin, businessSource, doctorId, env);

        QueryDoctorPatientDiagParam param = new QueryDoctorPatientDiagParam();
        param.setDoctorId(doctorId);
        param.setUserPin(pin);
        param.setType(UNFINISH_ORDER);
        Map<String, Object> extraParams = new HashMap<>();
        extraParams.put("excludeDiagTypeList",new ArrayList<>(Arrays.asList(10001,10014,40000,40001,40019,40023,40026)));
        param.setExtraParams(extraParams);
        // rpc查询问诊单
//        List<Map<String, Object>> diagList = doctorPatientExportRpc.queryDiagInfoList(param);
        QueryAppendDoctorDiagInfoParam queryAppendDoctorDiagInfoParam  = new QueryAppendDoctorDiagInfoParam();
        queryAppendDoctorDiagInfoParam.setDoctorId(doctorId);
        queryAppendDoctorDiagInfoParam.setUserPin(pin);
        queryAppendDoctorDiagInfoParam.setAppendDoctorDiagType(Lists.newArrayList(10037));
        queryAppendDoctorDiagInfoParam.setCommonQueryCondition(param);
        List<Map<String, Object>> diagList = orderListService.queryDoingAppendDoctorDiagInfo(queryAppendDoctorDiagInfoParam);

        //遍历查到的订单列表，如果有订单状态为待支付，则取消订单，如果有已支付订单，则放入已支付的列表
        List<Map> diagPayedList = new LinkedList<>();//存放已支付订单
        List<Map> toPayList = new LinkedList<>();//存放待支付订单
        if(CollectionUtil.isNotEmpty(diagList)){
            diagList.forEach(item->{
                if (Objects.nonNull(item) && WAIT_TO_PAY.equals(item.get("payStatus").toString())) {
                    toPayList.add(item);
                }else if(Objects.nonNull(item) && PAYED.equals(item.get("payStatus").toString())){
                    diagPayedList.add(item);
                }
            });
        }
        // 查询医患待接诊的
        // 查询患者待支付的圈定10037问诊单类型
        String tenantType = null;
        //如果diagList有已支付的订单，排序取最新单；
        if(!ObjectUtils.isEmpty(diagPayedList)){
            logger.info("FrontFassQueryMultipleOrderByPatientAndDoctorScript->run,diagPayedList={}",diagPayedList);
            diagPayedList.sort(Comparator.comparing(o -> o.get("orderTime").toString()));
            Map<String,Object> map= diagPayedList.get(diagPayedList.size()-1);
            logger.info("FrontFassQueryMultipleOrderByPatientAndDoctorScript->run,map={}",map);
            if (!ObjectUtils.isEmpty(map)) {
                tenantType = (String) map.get("tenantType");
            }
            String url = (String) AviatorEvaluator.execute("'https://im.healthjd.com/im/?diagId='+platformDiagId+'&hy_entry=HistoryInquiries_Card'", map, true);
            if ((Integer) map.get("diagType") == 10000 && map.get("businessStatus") != null && (Integer) map.get("businessStatus") != 0){
                url = (String) AviatorEvaluator.execute("'https://m.healthjd.com/s/preInquiryNew?doctorId='+doctorId+'&inquiryGuideScene=94&serviceTypeId=1&skuId='+skuId+'&inDiagId='+platformDiagId+'&orderId='+orderId", map, true);

            }
            //卫材
            if (StringUtil.isNotBlank(tenantType) && "JD1000".equals(tenantType)) {
                if(FrontConstant.PRODUCTION_ENV.equals(env)) {
                    url = "https://hospital.healthjd.com/smk/consult/inquirylist?pageIndex=1&pageSize=20&diagType=[10000,20000,30000]";
                } else {
                    //预发地址，线上去掉 -yf
                    url = "https://hospital-yf.healthjd.com/smk/consult/inquirylist?pageIndex=1&pageSize=20&diagType=[10000,20000,30000]";
                }
            }

            // 处理有进行中问诊单跳转im页的地址
            String innerBusinessData = (String) map.get("innerBusinessData");
            if (StringUtil.isNotBlank(innerBusinessData)) {
                JSONObject innerJson = JsonUtil.parseObject(innerBusinessData);
                if (innerJson.containsKey("familyServiceCardInnerData")) {
                    JSONObject familyCardJson = innerJson.getJSONObject("familyServiceCardInnerData");
                    if (familyCardJson.containsKey("beneficialProvider")) {
                        Integer beneficialProvider = familyCardJson.getInteger("beneficialProvider");
                        if (Objects.equals(beneficialProvider, Integer.valueOf(217))) {
                            // 217是博瑞的单，im链接要换成博瑞的im链接
                            url = "https://outim.healthjd.com/chat/inquiry/?diagId=" + map.get("platformDiagId");
                        }
                    }
                }
            }

            // 根据业务来源拼接
            if (Objects.nonNull(businessSource)) {
                url = url + "&businessSource=" + businessSource;
                if (isExternal(businessSource)) {
                    url = url + "&external_h5=true";
                }
            }
            logger.info("FrontFassQueryMultipleOrderByPatientAndDoctorScript->url={}", url);
            result.put("text","您有进行中的订单，正在进入问诊/咨询页面");
            result.put("url",url);
            result.put("multipleOrderType",0);
            logger.info("FrontFassQueryMultipleOrderByPatientAndDoctorScript->run|result={}",result);
            return result;
        }
        //如果有待支付的订单
        if(!ObjectUtils.isEmpty(toPayList)){
            logger.info("FrontFassQueryMultipleOrderByPatientAndDoctorScript->run,toPayList={}",toPayList);
            toPayList.sort(Comparator.comparing(o -> o.get("orderTime").toString()));
            String text = "您有未支付订单，您可以到[我的-待支付订单]进行处理。";
            Map<String,Object> map= toPayList.get(toPayList.size()-1);
            if (!ObjectUtils.isEmpty(map)) {
                tenantType = (String) map.get("tenantType");
            }

            String url = (String) AviatorEvaluator.execute("'https://m.healthjd.com/s/inquiry/history/?queryId=81&diagId='+platformDiagId+'&orderId='+orderId", toPayList.get(0));
            //卫材
            if (StringUtil.isNotBlank(tenantType) && "JD1000".equals(tenantType)) {
                if(FrontConstant.PRODUCTION_ENV.equals(env)){
                    url = "https://hospital.healthjd.com/smk/consult/inquirylist?pageIndex=1&pageSize=20&diagType=[10000,20000,30000]";
                } else {
                    //预发地址，线上去掉 -yf
                    url = "https://hospital-yf.healthjd.com/smk/consult/inquirylist?pageIndex=1&pageSize=20&diagType=[10000,20000,30000]";
                }
            }
            // 根据业务来源拼接
            if (Objects.nonNull(businessSource)) {
                url = url + "&businessSource=" + businessSource;
                if (isExternal(businessSource)) {
                    url = url + "&external_h5=true";
                }
            }
            logger.info("FrontFassQueryMultipleOrderByPatientAndDoctorScript->url={}", url);
            result.put("multipleOrderType",1);
            result.put("url",url);
            result.put("text",text);
            logger.info("FrontFassQueryMultipleOrderByPatientAndDoctorScript->run|result={}",result);
            return result;
        }
        return result;
    }

    /**
     * 判断当前是否是站外环境
     * @return
     */
    private Boolean isExternal(String businessSource) {
        logger.info("FrontFassQueryMultipleOrderByPatientAndDoctorScript->isExternal->businessSource:{}", businessSource);
        if (StringUtil.isBlank(businessSource)) {
            return false;
        }
        QueryBusinessSourceMappingInfoParam param = new QueryBusinessSourceMappingInfoParam();
        param.setBusinessSource(businessSource);
        Map<String, Object> stringObjectMap = businessSourceService.queryBusinessSourceMappingInfo(param);
        if (MapUtils.isEmpty(stringObjectMap)) {
            logger.info("FrontFassQueryMultipleOrderByPatientAndDoctorScript->isExternal->businessSource:{}, external-false", businessSource);
            return false;
        }
        String siteType = (String) stringObjectMap.get("siteType");
        boolean external = Objects.equals("external", siteType);
        logger.info("FrontFassQueryMultipleOrderByPatientAndDoctorScript->isExternal->businessSource:{}, external:{}", businessSource, external);
        return external;
    }
}
