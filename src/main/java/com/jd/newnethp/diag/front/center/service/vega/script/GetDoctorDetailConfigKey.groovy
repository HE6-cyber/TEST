package com.jd.newnethp.diag.front.center.service.vega.script

import com.google.common.collect.Sets
import com.jd.medicine.base.common.constant.SystemConstant
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.pop.nethp.base.export.enums.ProfessionTypeEnum
import com.jd.ump.profiler.proxy.Profiler
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO
import org.slf4j.MDC

import javax.annotation.Resource

/**
 * @Author liliting1
 * @Date 2024/4/23
 * @Description:
 * @Version 1.0
 */
class GetDoctorDetailConfigKey extends SingletonScript{

    @Resource
    private GrayscaleService grayscaleService;

    private Set<Long> whiteList = Sets.newHashSet(351112835204l,309312094668l,333312488808l,367513617217l,338912568566l,374413730135l,371513714407l,379013740732l,299911930834l,
            358113273035l,300511942849l,358113265127l,301011949680l,336512544824l,367413619604l,359713350435l,364313579314l,357913265422l,300011938763l,331412429301L,
            368513624065l,371813696837l);

    @Override
    Object run(Binding binding) {
        logger.info("GetDoctorDetailConfigKey->run={}", JsonUtil.toJSONString(binding));
        String doctorDetailConfigKey = null;
        try {
            DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = null;
            if (binding.hasVariable("doctorInfoDetailClientDTO")) {
                doctorInfoDetailClientDTO = (DoctorInfoDetailClientDTO) binding.getVariable("doctorInfoDetailClientDTO");
            }
            if (binding.hasVariable("doctorDetailConfigKey")) {
                doctorDetailConfigKey = binding.getVariable("doctorDetailConfigKey");
            }
            QueryDoctorDetailParam queryDoctorDetailPara;
            if (binding.hasVariable("queryDoctorDetailParam")) {
                queryDoctorDetailPara =  binding.getVariable("queryDoctorDetailParam");
            }
            if (Objects.equals(queryDoctorDetailPara.getDoctorDetailScence(),"main") || Objects.equals(doctorDetailConfigKey,DuccConstant.DOCTOR_DETAIL_CONFIG)){
                //心理咨询师-6    心理治疗师=17
                List<ProfessionInfoClientDTO> professionInfoList = doctorInfoDetailClientDTO.getProfessionInfoList();
                logger.info("GetDoctorDetailConfigKey->run,doctorId={},professionInfoList={}",doctorInfoDetailClientDTO.getDoctorId(), JsonUtil.toJSONString(professionInfoList));
                if (CollectionUtil.isNotEmpty(professionInfoList) && professionInfoList.size()>0) {
                    ProfessionInfoClientDTO professionInfoClientDTO = professionInfoList.get(0);
                    if (ProfessionTypeEnum.PROFESSION_COUNSELORS.getType() == professionInfoClientDTO.getProfessionType()
                            || professionInfoClientDTO.getProfessionType() == 17) {
                        //是否是展示新页面的咨询师
                        Boolean isNew = whiteList.contains(doctorInfoDetailClientDTO.getDoctorId());
                        if (isNew) {
                            logger.info("GetDoctorDetailConfigKey->run=3");
                            PageTouchstoneResult pageTouchstoneResult = pageGrayResult(queryDoctorDetailPara.getPin());
                            if (pageTouchstoneResult.getGrayscaleResultBool()) {
                                doctorDetailConfigKey = DuccConstant.DOCTOR_DETAIL_CONFIG + "_" + DuccConstant.PROFESSION_COUNSELORS_SCENE;
                            }
                        }
                        logger.info("GetDoctorDetailConfigKey->run,doctorDetailConfigKey={}", doctorDetailConfigKey);
                        Map result = new HashMap();
                        result.put("result", doctorDetailConfigKey);
                        return result;
                    }
                }
           }
            if (Objects.equals(queryDoctorDetailPara.getBusinessSource(),"fuHeHealth")) {
                logger.info("GetDoctorDetailConfigKey->run,fuHeHealth doctorDetailConfigKey={}", doctorDetailConfigKey);
                doctorDetailConfigKey = DuccConstant.DOCTOR_DETAIL_CONFIG + "_external_h5_fuHeHealth";
                Map result = new HashMap();
                result.put("result", doctorDetailConfigKey);
                return result;
            }
        }catch (Exception e){
            logger.error("GetDoctorDetailConfigKey->error",e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_COMMONRPC_ERROR,
                    String.format("处理doctorDetail配置异常,logId=%s", MDC.get(SystemConstant.RX_LOGID)));
        }
        return null;
    }

        /**
         * 咨询师主页 满足返回true
         * @param userPin
         * @return
         */
        private PageTouchstoneResult pageGrayResult(String userPin){
            if (Objects.isNull(userPin)){
                PageTouchstoneResult grayResult = new PageTouchstoneResult();
                grayResult.setGrayscaleResultBool(true)
                return grayResult;
            }
            //开始灰度
            PageABTestDTO dto=new PageABTestDTO();
            dto.setPageName(GrayscaleConstants.CONSULTANT_MAIN_PAGE);
            dto.setPin(userPin==null?GrayscaleConstants.DEFAULT_NULL_PIN:userPin);
            dto.setBoolDefaultValue(true);
            PageTouchstoneResult grayResult = grayscaleService.pageTouchstone(dto);
            return  grayResult;
        }
}