package com.jd.newnethp.diag.front.center.script

import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.nethp.rx.doctor.export.dto.RxInfoDTO
import com.jd.newnethp.diag.front.center.common.enums.JmiBusinessOrderStatusEnum
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MainOrderDetailDTO
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailContextDTO
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailModuleDTO
import com.jd.newnethp.vega.actuator.jsf.InvokeMeta
import com.jd.newnethp.vega.actuator.jsf.JsfActuator
import org.slf4j.Logger
import org.slf4j.LoggerFactory

import java.util.concurrent.ConcurrentHashMap

/**
 * 描述
 * author zhangshaodi
 * @date 2023/3/22 14:53
 */
class OrderDetailRecommendQuickConsultation extends Script{
    private Logger logger = LoggerFactory.getLogger(getClass());

    static InvokeMeta scaleExportServiceJsf = new InvokeMeta();
    static {
        scaleExportServiceJsf.setAlias("jdhyf");
        scaleExportServiceJsf.setTimeout(5000);
        scaleExportServiceJsf.setToken("123456");
        scaleExportServiceJsf.setInterfaceId("com.jd.nethp.rx.doctor.export.service.RxCenterDoctorExportService");
    }
    @Override
    Object run() {
        Binding binding = this.getBinding();
        JsfActuator actuator = (JsfActuator) binding.getVariable("vega-actuator-jsf");
        logger.info("OrderDetailRecommendQuickConsultation param:{}", JsonUtil.toJSONString(binding.getVariable("param")));
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            logger.error("OrderDetailRecommendQuickConsultation paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        HashMap<String,Object> mapOrderDetailContextDTO = (HashMap<String,Object>)paramObj;
        OrderDetailContextDTO orderDetailContextDTO = (OrderDetailContextDTO)mapOrderDetailContextDTO.get("orderDetailContextDTO")
        logger.info("OrderDetailRecommendQuickConsultation orderDetailContextDTO:{}", JsonUtil.toJSONString(orderDetailContextDTO));
        NethpDiagInfo nethpDiagInfo = orderDetailContextDTO.getNethpDiagInfo();
        logger.info("OrderDetailRecommendQuickConsultation nethpDiagInfo:{}", JsonUtil.toJSONString(nethpDiagInfo));
        if(JmiBusinessOrderStatusEnum.DIAG_FINISH_ALL.getStatus().equals(nethpDiagInfo.getDiagnoseStatus())){
            Long diagId = nethpDiagInfo.getPlatformDiagId();
            String doctorPin = nethpDiagInfo.getDoctorPin();
            String[] queryScaleInfoParaTypes = getQueryScaleInfoParaTypes();
            Object[] queryScaleInfoRegArgs = getQueryScaleInfoRegArgs(diagId,doctorPin);
            logger.info("OrderDetailRecommendQuickConsultation queryScaleInfoRegArgs:{}", JsonUtil.toJSONString(queryScaleInfoRegArgs));
            Object jsfResultObj = actuator.invoke(scaleExportServiceJsf, "findRxInfoListByDiagId", queryScaleInfoParaTypes, queryScaleInfoRegArgs);
            logger.info("OrderDetailRecommendQuickConsultation jsfResultObj:{}", JsonUtil.toJSONString(jsfResultObj));
            Map<String, Object> jsfResult = (Map<String, Object>) jsfResultObj;
            logger.info("OrderDetailRecommendQuickConsultation jsfResult:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult == null || BusinessErrorCode.SUCCESS.getCode() != jsfResult.get("code")) {
                throw new RuntimeException("接口请求异常");
            }

            if(Objects.isNull(jsfResult.get("data"))){
               logger.info("OrderDetailRecommendQuickConsultation data is null")
                return null;
            }

            List<RxInfoDTO> rxInfoList = (List<RxInfoDTO>)jsfResult.get("data");
            logger.info("OrderDetailRecommendQuickConsultation rxInfoList:{}", JsonUtil.toJSONString(rxInfoList));
            if(CollectionUtil.isNotEmpty(rxInfoList)){
                RxInfoDTO rxInfoDTO = rxInfoList.get(0);
                String diagResult = rxInfoDTO.getDiagResult();
                OrderDetailModuleDTO orderDetailModuleDTO = orderDetailContextDTO.getOrderDetailModuleDTO();
                Object recommendQuickConsultation = orderDetailModuleDTO.getOrderDetailConfig().get("recommendQuickConsultation");
                Map<String,String> quickConsultation=(Map<String,String>)recommendQuickConsultation;
                if(StringUtil.isNotBlank(diagResult)){
                    String defaultTitle = quickConsultation.get("defaultTitle");
                    String title = defaultTitle.replace("{diagResult}",diagResult);
                    quickConsultation.put("title",title);

                }else {
                    String defaultTitle = quickConsultation.get("defaultTitle");
                    quickConsultation.put("title",defaultTitle);
                }

                MainOrderDetailDTO result = orderDetailContextDTO.getResult();
                if(result.getExtendMap() == null){
                    Map<String, Object> getExtendMap = new ConcurrentHashMap<>();
                    getExtendMap.put("recommendQuickConsultation",quickConsultation);
                    result.setExtendMap(getExtendMap);
                }else {
                    result.getExtendMap().put("recommendQuickConsultation",quickConsultation);
                }
            }
        }
        return null;
    }


    private String[] getQueryScaleInfoParaTypes() {
        return new String[] {"java.lang.Long", "java.lang.String"};
    }

    private Object[] getQueryScaleInfoRegArgs(Long diagId,String doctorPin) {
        Object[] queryScaleInfoRegArgs = new Object[2];
        queryScaleInfoRegArgs[0]= diagId;
        queryScaleInfoRegArgs[1]= doctorPin;
        return queryScaleInfoRegArgs;
    }
}
