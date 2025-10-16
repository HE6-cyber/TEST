package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit.vega;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.inventory.export.service.insurance.dto.CheckPolicyEligibilityRequest;
import com.jd.medicine.inventory.export.service.insurance.dto.CheckPolicyEligibilityResponse;
import com.jd.newnethp.diag.front.center.common.constants.DoctorCompConstants;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.service.rpc.inventory.insurance.InsuranceExportServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 医生列表展示服务入口
 * @author yaohongwei
 * @DATA 2023年5月10日 17:52:33
 * @date 2024-08-22 15:07
 */
public class DoctorListVegaServiceShowNewTest extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 用于调用保险服务的Rpc接口
     */
    @Autowired
    private InsuranceExportServiceRpc insuranceExportServiceRpc;

    @Override
    public Object run(Binding binding) {

        // 返回数据结构 Map<医生id字符串类型，Map<属性名，属性值>>
        Map<String, Map<String, Object>> result = new HashMap<>();

        // 搜索返回的医生列表信息
        List<DoctorListItemDTO> doctorListItemDtos = null;
        if (Objects.nonNull(binding.getVariable("doctorItemList"))) {
            doctorListItemDtos = (List<DoctorListItemDTO>) binding.getVariable("doctorItemList");
        }
        if (CollectionUtil.isEmpty(doctorListItemDtos)) {
            return result;
        }

        // 医生信息
        DoctorListSearchSupportDTO doctorListSearchSuppor = null;
        if (Objects.nonNull(binding.getVariable("doctorListSearchSuppor"))) {
            doctorListSearchSuppor = (DoctorListSearchSupportDTO) binding.getVariable("doctorListSearchSuppor");
        }

        List<DoctorDetailInfoDTO> doctorDetailsDTOS = null;
        if (Objects.nonNull(doctorListSearchSuppor)) {
            if (Objects.nonNull(doctorListSearchSuppor.getParamContext().get(DoctorCompConstants.DOCTOR_DETAILS))) {
                doctorDetailsDTOS = (List<DoctorDetailInfoDTO>) doctorListSearchSuppor.getParamContext().get(DoctorCompConstants.DOCTOR_DETAILS);
            }
        }

        for (DoctorListItemDTO doctorListItemDto : doctorListItemDtos) {
            // 处理准时保展示逻辑
            this.doctorOnTimeInsurance(doctorListSearchSuppor, doctorListItemDto);
        }
        logger.info("DoctorListVegaServiceShowNewTest.result result:{}", JsonUtil.toJSONString(result));
        return result;
    }


    /**
     * 检查医生是否有准时保服务，并在医生详情中添加相应的标识。
     * @param doctorListSearchSuppor 搜索医生列表的支持DTO，包含用户Pin码。
     * @param doctorDetailInfoDTO 医生详细信息DTO，包含医生服务列表。
     */
    private void doctorOnTimeInsurance(DoctorListSearchSupportDTO doctorListSearchSuppor, DoctorListItemDTO doctorDetailInfoDTO) {
        try {
            logger.info("DoctorListVegaServiceShowNew->doctorOnTimeInsurance,doctorDetailInfoDTO={}", JsonUtil.toJSONString(doctorDetailInfoDTO));
            // 如果有义诊服务，就不展示准时保了
            if(null != doctorDetailInfoDTO.getPriceDiscountsVolunteerDiag()){
                if(doctorDetailInfoDTO.getPriceDiscountsVolunteerDiag().getVolunteerDiag() && doctorDetailInfoDTO.getPriceDiscountsVolunteerDiag().getActivityRemainingNum()>0){
                    return;
                }
            }
            // 定向图文的skuId
            List<Services> finalServiceInfoList = doctorDetailInfoDTO.getServiceList();
            if(CollectionUtil.isEmpty(finalServiceInfoList)){
                return;
            }
            Long skuId=null;
            for (Services services : finalServiceInfoList){
                // 判断是否有限次的，如果有限次的，就不展示准时保了
                if(null!=services.getServiceGroupId() && services.getServiceGroupId().equals(1009) && Objects.equals(services.getOnSellStatus(), 8)){
                    return;
                }
                // 获取到定向图文的skuId
                if(null!=services.getServiceTypeId() && services.getServiceTypeId().equals(1) && services.getBusinessTypeId()==0 &&services.getSceneCode().equals("basic")){
                    skuId=services.getSkuId();
                }
            }
            CheckPolicyEligibilityRequest checkPolicyEligibilityRequest = new CheckPolicyEligibilityRequest();
            checkPolicyEligibilityRequest.setUserPin(doctorListSearchSuppor.getPin());
            checkPolicyEligibilityRequest.setSkuId(skuId);
            checkPolicyEligibilityRequest.setPolicyTypeId("timelyShield");
            if(null !=skuId){
                // 判断是否有准时保服务
                CheckPolicyEligibilityResponse checkPolicyEligibilityResponse = insuranceExportServiceRpc.checkPolicyEligibility(checkPolicyEligibilityRequest);
                if(Objects.nonNull(checkPolicyEligibilityResponse) && Objects.equals(checkPolicyEligibilityResponse.isEligible(),Boolean.TRUE)){
                    Map<String, Object> extendInfo = doctorDetailInfoDTO.getExtendInfo();
                    if (extendInfo == null){
                        extendInfo = new HashMap<>();
                    }
                    extendInfo.put("isOnTimeInsuranceUrl","https://pro.m.jd.com/mall/active/BU7FEWvhhysMD6pMM5AbZqmW2kF/index.html?showhead=no");
                    extendInfo.put("isOnTimeInsuranceFlag",Boolean.TRUE);
                    doctorDetailInfoDTO.setExtendInfo(extendInfo);
                    logger.info("DoctorListVegaServiceShowNew->doctorOnTimeInsurance,extendInfo={}", JsonUtil.toJSONString(extendInfo));
                }
            }
        }catch (Exception e){
            logger.error("DoctorListVegaServiceShowNew->doctorOnTimeInsurance,error.e",e);
        }
    }
}
