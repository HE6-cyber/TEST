package com.jd.newnethp.diag.front.center.service.script.doctordetail

import com.jd.matrix.core.ducc.utils.JsonUtil
import com.jd.medicine.base.common.constant.SystemConstant
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.spring.SpringContextHolder
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO
import com.jd.newnethp.diag.front.center.service.patient.base.RecommendedDoctorAsyncService
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.slf4j.MDC
import java.util.concurrent.Future
import java.util.concurrent.TimeUnit

/**
 * 批量查询医生详情
 * author zhangshaodi
 * FrontFassDoctorDetailList
 * @date 2023/4/8 11:22
 */
class FrontFassDoctorDetailList extends Script{
    private Logger logger = LoggerFactory.getLogger(getClass());
    @Override
    Object run() {

        Binding binding = this.getBinding();
        logger.info("DoctorDetailListFass channel:{}", binding.getVariable("channel"));
        Object channelObj = binding.getVariable("channel");
        if(Objects.isNull(channelObj)){
            logger.error("DoctorDetailListFass channelObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Integer channel = (Integer)channelObj;

        logger.info("DoctorDetailListFass doctorList:{}", binding.getVariable("doctorIdList"));
        Object doctorIdListObj = binding.getVariable("doctorIdList");
        if(Objects.isNull(doctorIdListObj)){
            logger.error("DoctorDetailListFass doctorIdListObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        List doctorIdList = (List)doctorIdListObj;

        logger.info("DoctorDetailListFass pin:{}", binding.getVariable("pin"));
        Object pinObj = binding.getVariable("pin");
        String pin = "";
        if(!Objects.isNull(pinObj)){
            pin = (String)pinObj;
        }

        List<DoctorDetailConfigDTO> list = new ArrayList<>();
        RecommendedDoctorAsyncService recommendedDoctorAsyncService = SpringContextHolder.getBean("recommendedDoctorAsyncServiceImpl");
        Collection<Future<DoctorDetailConfigDTO>> futures = new ArrayList<>();
        for (Long doctorId : doctorIdList){
            logger.info("DoctorDetailListFass doctorId={}", doctorId);

            QueryDoctorDetailParam queryDoctorDetailParam = new QueryDoctorDetailParam();
            if(StringUtil.isNotBlank(pin)){
                queryDoctorDetailParam.setPin(pin);
            }
            queryDoctorDetailParam.setStatus(-1);
            queryDoctorDetailParam.setDoctorId(doctorId);
            queryDoctorDetailParam.setChannel(channel);
            Future<DoctorDetailConfigDTO> doctorDetailConfigDTO = recommendedDoctorAsyncService.getDoctorDetailData(queryDoctorDetailParam,MDC.get(SystemConstant.RX_LOGID),MDC.get(SystemConstant.NHP_TRACE_LOGID));
            futures.add(doctorDetailConfigDTO);
        }

        //阻塞主线程，等到其他线程返回结果才取消阻塞  超时时间设置为500毫秒
        for (Future<DoctorDetailConfigDTO> future : futures) {
            try {
                DoctorDetailConfigDTO doctorDetailConfigDTO = future.get(1000, TimeUnit.MILLISECONDS);
                setServiceUrl(doctorDetailConfigDTO);
                list.add(doctorDetailConfigDTO);
            } catch (Exception e) {
                logger.error("DoctorDetailListFass-->getDoctorDetailData --> future.get", e);
            }
        }

        Map<String,List<DoctorDetailConfigDTO>> map = new HashMap<>();
        map.put("doctorDetail",list);
        return map;
    }

    void setServiceUrl(DoctorDetailConfigDTO doctorDetailConfigDTO){
        List<Services> services = doctorDetailConfigDTO.getServiceList();
        for(Services service : services){
            Integer serviceTypeId = service.getServiceTypeId();
            Integer businessTypeId = service.getBusinessTypeId();
            Map<String,String> urlMap = getJumpUrl();
            logger.info("setServiceUrl urlMap={}", JsonUtil.toString(urlMap));
            String jumpUrl = urlMap.get(serviceTypeId+"#"+businessTypeId);
            if(StringUtil.isNotBlank(jumpUrl)){
                Long skuId = service.getSkuId();
                Long doctorId = doctorDetailConfigDTO.getDoctorId();
                String origJumpUrl = jumpUrl+"&skuId=" + skuId + "&serviceTypeId=" + serviceTypeId + "&id=" + doctorId;
                service.setDoctorServiceJumpUrl(origJumpUrl);
            }
        }


    }

    /**
     * 获取医生服务的跳转地址
     * @return
     */
    Map<String,String> getJumpUrl(){
        Map<String,String> map = new HashMap<>();
        //图文
        map.put("1#0","https://m.healthjd.com/s/preInquiry?sourceId=1");
        //视频
        map.put("2#0","https://m.healthjd.com/s/videoInquiryNew?sourceId=1");
        //电话
        map.put("3#0","https://m.healthjd.com/s/phoneInquiryNew?sourceId=1");
        return map;
    }
}
