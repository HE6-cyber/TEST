package com.jd.newnethp.diag.front.center.script

import com.jd.medicine.b2c.base.export.domain.Pagination
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.spring.SpringContextHolder
import com.jd.newnethp.diag.front.center.service.patient.follow.DoctorFollowService
import com.jd.newnethp.diag.review.center.export.dto.DoctorFollowQueryDTO
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * 查关注的医生列表并发那会关注医生的总数量
 * FrontFassGetFollowListByUserPinWithTotalNumber
 * author zhangshaodi
 * @date 2023/4/18 15:24
 */
class GetFollowListByUserPinWithTotalNumber extends SingletonScript{
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    Object run(Binding binding) {
        try{
            logger.info("FrontFassGetFollowListByUserPinWithTotalNumber pin:{}", binding.getVariable("pin"));
            Object pinObj = binding.getVariable("pin");
            if(Objects.isNull(pinObj)){
                logger.error("GetFollowListByUserPinWithTotalNumber pinObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            String pin = (String)pinObj;

            logger.info("GetFollowListByUserPinWithTotalNumber tenantType:{}", binding.getVariable("tenantType"));
            Object tenantTypeObj = binding.getVariable("tenantType");
            if(Objects.isNull(tenantTypeObj)){
                logger.error("GetFollowListByUserPinWithTotalNumber tenantTypeObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            String tenantType = (String)tenantTypeObj;

            logger.info("GetFollowListByUserPinWithTotalNumber index:{}", binding.getVariable("index"));
            Object indexObj = binding.getVariable("index");
            if(Objects.isNull(indexObj)){
                logger.error("GetFollowListByUserPinWithTotalNumber indexObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            Integer index = (Integer)indexObj;

            logger.info("GetFollowListByUserPinWithTotalNumber pageSize:{}", binding.getVariable("pageSize"));
            Object pageSizeObj = binding.getVariable("pageSize");
            if(Objects.isNull(pageSizeObj)){
                logger.error("GetFollowListByUserPinWithTotalNumber pageSizeObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            Integer pageSize = (Integer)pageSizeObj;
            DoctorFollowQueryDTO doctorFollowQueryDTO = new DoctorFollowQueryDTO();
            doctorFollowQueryDTO.setUserPin(pin);
            doctorFollowQueryDTO.setIndex(index);
            doctorFollowQueryDTO.setPageSize(pageSize);
            doctorFollowQueryDTO.setTenantType(tenantType);
            DoctorFollowService doctorFollowService = SpringContextHolder.getBean("doctorFollowServiceImpl");

            Pagination result = doctorFollowService.getFollowListByUserPinWithTotalNumber(doctorFollowQueryDTO);
            Map<String,Pagination> map = new HashMap<>();
            map.put("followDoctorList",result);
            return map;
        }catch (Exception e){
            logger.error("GetFollowListByUserPinWithTotalNumber-error",e);
        }
        return null;
    }


}
