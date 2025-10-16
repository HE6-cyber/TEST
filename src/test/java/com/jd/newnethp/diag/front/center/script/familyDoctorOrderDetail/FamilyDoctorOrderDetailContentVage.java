package com.jd.newnethp.diag.front.center.script.familyDoctorOrderDetail;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.FamilyCardOrderDetailDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.FamilyCardOrderDetailSkuDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailContextDTO;
import com.jd.newnethp.diag.front.center.service.utils.DiagUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 服务包订单详情页的文本信息
 */
public class FamilyDoctorOrderDetailContentVage extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Value('${ducc-env}')
    private String env;
    @Override
    public Object run(Binding binding) {

        logger.info("FamilyDoctorOrderDetailContentVage-->buildOrderDetailInfo inter");
        try {
            Object paramObj = binding.getVariable("param");
            if (Objects.isNull(paramObj)) {
                logger.error("FamilyDoctorOrderDetailContentVage paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            HashMap<String, Object> mapOrderDetailContextDTO = (HashMap<String, Object>) paramObj;
            OrderDetailContextDTO orderDetailContextDTO = (OrderDetailContextDTO) mapOrderDetailContextDTO.get("orderDetailContextDTO");
            logger.info("FamilyDoctorOrderDetailContentVage orderDetailContextDTO:{}", JsonUtil.toJSONString(orderDetailContextDTO));
            NethpDiagInfo nethpDiagInfo = orderDetailContextDTO.getNethpDiagInfo();
            FamilyCardOrderDetailDTO result = orderDetailContextDTO.getFamilyCardResult();
            this.setShopInfo(nethpDiagInfo,result);
            this.setServicePromise(result);
            this.updateFamilyCardOrderDetailDTOText(result);
            this.setFamilyCardOrderDetailSkuDTOList(nethpDiagInfo,result);

        } catch (Exception e) {
            logger.error("FamilyDoctorOrderDetailContentVage#buildOrderDetailInfo error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_ORDERDETAILCONTENTSERVICEIMPL_BUILDORDERDETAILINFO_ERROR, String.format("FamilyDoctorOrderPharmacistVage error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return null;
    }

    /**
     * 设置店铺信息
     * @param nethpDiagInfo
     * @param result
     */
    private void setShopInfo(NethpDiagInfo nethpDiagInfo, FamilyCardOrderDetailDTO result) {
        if (Integer.valueOf(40031).equals(result.getDiagType())){
            Map extendMap = result.getExtendMap();
            Map map = new HashMap();
            map.put("name","京东互联网医院");
            map.put("url","https://m.healthjd.com");
            extendMap.put("shopInfo",map);
        }
    }


    /**
     * 设置商品信息
     * @param nethpDiagInfo
     * @param result
     */
    private void setFamilyCardOrderDetailSkuDTOList(NethpDiagInfo nethpDiagInfo, FamilyCardOrderDetailDTO result) {
        if (Integer.valueOf(40031).equals(result.getDiagType()) && CollectionUtil.isNotEmpty(result.getFamilyCardOrderDetailSkuDTOList())){
//            FamilyCardOrderDetailSkuDTO dto = new FamilyCardOrderDetailSkuDTO();
//            dto.setSkuName(DiagUtil.getScaleName(nethpDiagInfo));
//            dto.setSkuImage(DiagUtil.getScaleHeaderImage(nethpDiagInfo));
//            List<FamilyCardOrderDetailSkuDTO> list = Arrays.asList(dto);
//            result.setFamilyCardOrderDetailSkuDTOList(list);
            String scaleId = DiagUtil.getScaleId(nethpDiagInfo);
            for (FamilyCardOrderDetailSkuDTO familyCardOrderDetailSkuDTO : result.getFamilyCardOrderDetailSkuDTOList()) {
                familyCardOrderDetailSkuDTO.setBuyNum(0);
                familyCardOrderDetailSkuDTO.setPayPrice(null);

                if (StringUtil.isNotEmpty(scaleId)){
                    familyCardOrderDetailSkuDTO.setSkuUrl("https://"+getDomain2()+"/Details?scaleId="+scaleId);

                    String businessData = nethpDiagInfo.getBusinessData();
                    if (StringUtil.isNotBlank(businessData)) {
                        JSONObject businessDataJson = JsonUtil.parseObject(businessData);
                        // 精品测评根据订单上的数据替换链接
                        if (businessDataJson.containsKey("funAssessment") && Objects.equals("emotion", businessDataJson.getString("funAssessment"))) {
                            familyCardOrderDetailSkuDTO.setSkuUrl("https://"+getDomain3()+"/fun-assessment/underwater/index?scaleId=" + scaleId);
                        }
                    }
                }
            }
        }
    }
    private String getDomain2(){
        String domain = "scale.healthjd.com";
        if(Objects.equals(env, "yfb")){
            domain = "scale-beta.healthjd.com";
        }
        return domain;
    }
    private String getDomain3(){
        String domain = "laputa.jd.com";
        if(Objects.equals(env, "yfb")){
            domain = "laputa-yf.jd.com";
        }
        return domain;
    }

    /**
     * 设置服务名称
     * @param result
     */
    private void updateFamilyCardOrderDetailDTOText(FamilyCardOrderDetailDTO result) {
        if (Integer.valueOf(40031).equals(result.getDiagType())){
            result.setServiceTypeString("量表测评");
        }
    }

    /**
     * 设置服务承诺
     */
    private void setServicePromise(FamilyCardOrderDetailDTO result) {
        if (!Integer.valueOf(40031).equals(result.getDiagType())){
            return;
        }
        Map extendMap = result.getExtendMap();
        Long orderId = result.getOrderId();
        String s = "[{\"text\":\"因个人心理特征复杂多样性，测评结果仅供参考，测试中如遇到问题，您可以\"},{\"text\":\"联系客服\",\"url\":\"https://jdcs.m.jd.com/chat/index.action?venderId=1&appId=jd.waiter&customerAppId=im.customer&entry=jd_m_internethospital_patient&orderId="+orderId+"\"},{\"text\":\"处理\"}]";
        List<Map> maps = JsonUtil.parseArray(s, Map.class);
        extendMap.put("servicePromise",maps);


    }
}
