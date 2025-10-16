package com.jd.newnethp.diag.front.center.script.doctordetail

import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.diag.front.center.common.enums.DoctorServiceEnum
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.ButtonDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO
import org.apache.commons.lang.math.NumberUtils

import java.util.logging.Logger

/**
 * 底部按钮逻辑构建
 * author liliting1
 * DoctorDetailSetConsultantData
 * @date 2024/4/10 11:27
 */
class DoctorDetailBottomButtonBuild extends SingletonScript {

    private static Logger logger = LogUtil.getLogger(DoctorDetailBottomButtonBuild.class);


    @Override
    Object run(Binding binding) {
        logger.info("DoctorDetailBottomButtonBuild script run->");
        if (Objects.isNull(binding.getVariable("doctorDetailConfigDTO"))) {
            logger.info("DoctorDetailBottomButtonBuild script doctorDetailConfigDTO is null");
            return null;
        }
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = null;
        if (binding.hasVariable("doctorInfoDetailClientDTO")) {
            doctorInfoDetailClientDTO = (DoctorInfoDetailClientDTO) binding.getVariable("doctorInfoDetailClientDTO");
        }
        DoctorDetailConfigDTO doctorDetailResponse = (DoctorDetailConfigDTO) binding.getVariable("doctorDetailConfigDTO");
        logger.info("DoctorDetailBottomButtonBuild script doctorId={},response={}", doctorDetailResponse.getDoctorId(), JsonUtil.toJSONString(doctorDetailResponse));
        QueryDoctorDetailParam param = null;
        if (binding.hasVariable("queryDoctorDetailParam")) {
            param = (QueryDoctorDetailParam) binding.getVariable("queryDoctorDetailParam");
        }
         //构建底部浮层按钮
        buildButton(doctorDetailResponse,param.getPin(),doctorInfoDetailClientDTO);
    }

/**
 * 底部固底按钮“向xxx医生咨询”，xxx为接诊医生名字。该按钮点击逻辑如下：
 当医生开通了图文服务，则直接跳往定向图文预问诊页：如
 https://m.healthjd.com/s/preInquiryNew?businessTypeId=0&doctorId=250710836710
 &inquiryGuideScene=68&pageFrom=undefined&saveSession=true&sceneCode=basic&serviceTypeId=1&skuId=9083443&sourceId=1
 当医生未开通定向图文但开通了其他服务，则直接跳往医生主页
 当医生所有服务下架或医生被注销，则底部按钮不展示
 */
    private void buildButton(DoctorDetailConfigDTO doctorDetailConfigDTO,String pin,DoctorInfoDetailClientDTO detailClientDTO) {
        List<Services> serviceList = doctorDetailConfigDTO.getServiceList();
        logger.info("DoctorDetailBottomButtonBuild->buildButtonAndPrice,serviceList={}", JsonUtil.toJSONString(serviceList));
        //当医生所有服务下架或医生被注销，则底部按钮不展示
        //是否有效 0 无效，1 有效
        if (CollectionUtil.isEmpty(serviceList) || Objects.equals(detailClientDTO.getStatus(), NumberUtils.INTEGER_ZERO)){
            return;
        }
        String url = null;
        String professionName = doctorDetailConfigDTO.getProfessionName();
        Map<String,Object> objectMap = doctorDetailConfigDTO.getExtendInfo();
        if (objectMap == null){
            objectMap = new HashMap<>();
            doctorDetailConfigDTO.setExtendInfo(objectMap);
        }
        ButtonDTO buttonDTO = new ButtonDTO();
        buttonDTO.setButtonText("向"+detailClientDTO.getDoctorName()+professionName+"咨询");
        Services imageTextService = serviceList.stream().filter(e -> DoctorServiceEnum.SERVICE_TYPE_IMAGE.getServiceType() == e.getServiceTypeId()).findFirst().orElse(null);
        if (imageTextService != null){
             url = "https://m.healthjd.com/s/preInquiryNew?businessTypeId=0&doctorId=%d&inquiryGuideScene=68&saveSession=true&sceneCode=basic&serviceTypeId=1&skuId=%d&sourceId=1";
            url = String.format(url,detailClientDTO.getDoctorId(),imageTextService.getSkuId());
        }else{
             url = "https://laputa.healthjd.com/doctor_home/doctorHome/home?doctorId=%d";
            url = String.format(url,detailClientDTO.getDoctorId());
        }
        buttonDTO.setJumpUrl(url);
        objectMap.put("bottomButton",buttonDTO);
        logger.info("DoctorDetailBottomButtonBuild->buildButton,doctorDetailConfigDTO={}",JsonUtil.toJSONString(doctorDetailConfigDTO));
    }


}
