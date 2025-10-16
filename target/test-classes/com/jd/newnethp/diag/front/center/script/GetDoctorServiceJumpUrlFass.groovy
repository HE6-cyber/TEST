package com.jd.newnethp.diag.front.center.script

import com.google.common.collect.Maps
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.util.BeanUtil
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.enums.BusinessTypeEnum
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value

/**
 * 获取服务跳转链接
 * author zhangshaodi
 *
 * @date 2023/5/16 21:26
 */
public class GetDoctorServiceJumpUrlFass extends SingletonScript {
    private static final String NEW_PRIVATE_DOCTOR_SPUURLDEV_DEV = "https://laputa-yf.healthjd.com/private-doctor/privateDoctor/home";
    private static final String NEW_PRIVATE_DOCTOR_SPUURLDEV_PRO = "https://laputa.healthjd.com/private-doctor/privateDoctor/home";
    private static final String OLD_PRIVATE_DOCTOR_SPUURLDEV = "https://m.healthjd.com/s/doctor/vipService?doctorId=";
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;
    @Value('${ducc-env}')
    private String env;
    @Override
    public Object run(Binding binding) {
        logger.info("QueryPrivateDoctorInfoFass pin:{}", binding.getVariable("pin"));
        Object pinObj = binding.getVariable("pin");
        if(Objects.isNull(pinObj)){
            logger.error("QueryPrivateDoctorInfoFass pinObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String pin = (String)pinObj;

        logger.info("QueryPrivateDoctorInfoFass doctorId:{}", binding.getVariable("doctorId"));
        Object doctorIdObj = binding.getVariable("doctorId");
        if(Objects.isNull(doctorIdObj)){
            logger.error("QueryPrivateDoctorInfoFass tenantTypeObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Long doctorId = (Long) doctorIdObj;

        logger.info("QueryPrivateDoctorInfoFass serviceTypeId:{}", binding.getVariable("serviceTypeId"));
        Object serviceTypeIdObj = binding.getVariable("serviceTypeId");
        if(Objects.isNull(serviceTypeIdObj)){
            logger.error("QueryPrivateDoctorInfoFass serviceTypeIdObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Integer serviceTypeId = (Integer)serviceTypeIdObj;

        logger.info("QueryPrivateDoctorInfoFass businessType:{}", binding.getVariable("businessType"));
        Object businessTypeObj = binding.getVariable("businessType");
        if(Objects.isNull(serviceTypeIdObj)){
            logger.error("QueryPrivateDoctorInfoFass businessTypeObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Integer businessType = (Integer)businessTypeObj;

        QueryDoctorDetailParam queryDoctorDetailParam = new QueryDoctorDetailParam();
        queryDoctorDetailParam.setPin(pin);
        queryDoctorDetailParam.setStatus(-1);
        queryDoctorDetailParam.setDoctorId(doctorId);
        DoctorDetailClientParam doctorDetailClientParam = covertParam(queryDoctorDetailParam);
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam);

        List<DoctorServiceInfoClientDTO> serviceInfoList = doctorInfoDetailClientDTO.getDoctorServiceInfoClientDTO();
        if (CollectionUtil.isEmpty(serviceInfoList)) {
            return Maps.newHashMap();
        }

        Boolean serviceOnSell = false;
        for(DoctorServiceInfoClientDTO doctorServiceInfoClientDTO : serviceInfoList){
            if(doctorServiceInfoClientDTO.getServiceTypeId() == serviceTypeId &&
                    doctorServiceInfoClientDTO.getBusinessTypeId() == businessType &&
                    doctorServiceInfoClientDTO.getOnSellStatus() == 8

            ){
                serviceOnSell = true;
                break;
            }
        }

        Map<String, String> map = new HashMap<>();
        if(serviceOnSell){
            if(serviceTypeId == 1 && businessType == 30){
                String newPrivateJumpUrl = getPrivateDoctorJumpUrl(doctorId,true);
                logger.info("QueryPrivateDoctorInfoFass newPrivateJumpUrl={}",newPrivateJumpUrl);
                map.put("doctorServiceJumpUrl",newPrivateJumpUrl);
                return map;
            }

            //老私人医生
            if(serviceTypeId == 1 && businessType == 8){
                String oldPrivateJumpUrl = getPrivateDoctorJumpUrl(doctorId,false);
                logger.info("QueryPrivateDoctorInfoFass oldPrivateJumpUrl={}",oldPrivateJumpUrl);
                map.put("doctorServiceJumpUrl",oldPrivateJumpUrl);
                return map;
            }
        }
        return map;
    }

    /**
     * 获取私人医生跳转地址
     * @param userPin
     * @param doctorId
     * @param isNewPrivateDoctor
     * @return
     */

    private String getPrivateDoctorJumpUrl (Long doctorId,Boolean isNewPrivateDoctor){
        String privateDoctorUrl = OLD_PRIVATE_DOCTOR_SPUURLDEV+doctorId;
        if(isNewPrivateDoctor){
            //新私人医生spu页
            if(Objects.equals(env, "yfb")){
                logger.info("PageSupportPrivateDoctorMessageShow dev");
                privateDoctorUrl = NEW_PRIVATE_DOCTOR_SPUURLDEV_DEV;
            }else {
                logger.info("PageSupportPrivateDoctorMessageShow pro");
                privateDoctorUrl = NEW_PRIVATE_DOCTOR_SPUURLDEV_PRO;
            }
        }
        return privateDoctorUrl;
    }

    /**
     * 查询参数转换
     * @param queryDoctorDetailParam 前端查询入参
     * @return 主数据接口查询入参
     */
    private DoctorDetailClientParam covertParam(QueryDoctorDetailParam queryDoctorDetailParam) {
        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
        BeanUtil.copyProperties(queryDoctorDetailParam, doctorDetailClientParam);
        List<Integer> businessTypeList = new ArrayList<>();
        businessTypeList.add(BusinessTypeEnum.COMMON.getType());
        businessTypeList.add(BusinessTypeEnum.FAMILY_SERVICE_PACK.getType());
        businessTypeList.add(BusinessTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getType());
        businessTypeList.add(BusinessTypeEnum.PLUS_SIGN_DIAG.getType());
        businessTypeList.add(BusinessTypeEnum.SLOW_DISEASE_SERVICE.getType());
        businessTypeList.add(BusinessTypeEnum.SURVEY_SKU_BUSINESS_TYPE.getType());
        businessTypeList.add(BusinessTypeEnum.NEW_PRIVATE_DOCTOR.getType());
        doctorDetailClientParam.setBusinessTypeList(businessTypeList);
        if (StringUtil.isEmpty(queryDoctorDetailParam.getTenantId())) {
            doctorDetailClientParam.setTenantId(TenantTypeEnum.JD_JD.getCode());
        }
        return doctorDetailClientParam;
    }
}
