package com.jd.newnethp.diag.front.center.script

import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.spring.SpringContextHolder
import com.jd.newnethp.diag.front.center.service.patient.follow.DoctorFollowService
import com.jd.newnethp.diag.review.center.export.dto.DoctorFollowDTO
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * 查询关注关系
 * 入参是userPin  和  doctorID的集合 查看是否有关注关系
 * FrontFassFollowRelation
 * author zhangshaodi
 * @date 2023/4/12 20:39
 */
class FollowRelationFass extends Script{
    private Logger logger = LoggerFactory.getLogger(getClass());
    @Override
    Object run() {

        Binding binding = this.getBinding();
        logger.info("FollowRelationFass pin:{}", binding.getVariable("pin"));
        Object pinObj = binding.getVariable("pin");
        if(Objects.isNull(pinObj)){
            logger.error("FollowRelationFass pinObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String pin = (String)pinObj;

        logger.info("FollowRelationFass tenantType:{}", binding.getVariable("tenantType"));
        Object tenantTypeObj = binding.getVariable("tenantType");
        if(Objects.isNull(tenantTypeObj)){
            logger.error("FollowRelationFass tenantTypeObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String tenantType = (String)tenantTypeObj;

        logger.info("FollowRelationFass doctorList:{}", binding.getVariable("doctorIdList"));
        Object doctorIdListObj = binding.getVariable("doctorIdList");
        if(Objects.isNull(doctorIdListObj)){
            logger.error("FollowRelationFass doctorIdListObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        List doctorIdList = (List)doctorIdListObj;

        DoctorFollowService doctorFollowService = SpringContextHolder.getBean("doctorFollowServiceImpl");

        Map<Long,Boolean> map = new HashMap<>();
        for(Long doctorId : doctorIdList){

            try{
                DoctorFollowDTO doctorFollowDTO = new DoctorFollowDTO();
                doctorFollowDTO.setDoctorId(doctorId);
                doctorFollowDTO.setUserPin(pin);
                doctorFollowDTO.setTenantType(tenantType);
                Boolean result = doctorFollowService.isFollowed(doctorFollowDTO);
                map.put(doctorId,result);
            }catch (Exception e){
                logger.error("FollowRelationFass#isFollowed error doctorId={}",e,doctorId);
                map.put(doctorId,false);
            }
        }
        return map;
    }
}
