package com.jd.newnethp.diag.front.center.service.patient.base.impl;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.LogSDKUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.doctordetail.DoctorDetailInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBasicService;
import com.jd.newnethp.diag.front.center.service.patient.base.RecommendedDoctorAsyncService;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.concurrent.Future;

/**
 * 批量查医生信息
 * author zhangshaodi
 *
 * @date 2023/4/8 14:26
 */
@Service
public class RecommendedDoctorAsyncServiceImpl implements RecommendedDoctorAsyncService {
    Logger logger= LoggerFactory.getLogger(getClass());
    @Resource
    private DoctorDetailInfoService doctorDetailInfoService;
    @Override
    @Async("batchQueryDoctorDetailThreadPoolTaskExecutor")
    public Future<DoctorDetailConfigDTO> getDoctorDetailData(QueryDoctorDetailParam queryDoctorDetailParam, String logId, String traceId) {
        try{
            //设置logId traceId
            LogSDKUtil.setTraceId(logId, traceId);
            DoctorDetailConfigDTO doctorDetailData = doctorDetailInfoService.getDoctorMainDetail(queryDoctorDetailParam);
            //DoctorDetailConfigDTO doctorDetailData = doctorBasicService.getDoctorDetailData(queryDoctorDetailParam);
            return new AsyncResult<>(doctorDetailData);
        }catch (Exception e){
            logger.error("RecommendedDoctorAsyncServiceImpl#getDoctorDetailData -> 执行异常", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_DETAIL_BUILD_INFO_ERROR, String.format("doctorId:%】查询异常，logId:%s, 异常信息：%s", queryDoctorDetailParam.getDoctorId(), MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
            return new AsyncResult<>(null);
        }finally {
            LogSDKUtil.setTraceIdNull();
        }
    }
}
