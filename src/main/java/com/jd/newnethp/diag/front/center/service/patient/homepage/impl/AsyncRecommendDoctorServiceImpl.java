package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.*;
import com.jd.nethp.model.center.export.domain.DoctorRecommendRankDTO;
import com.jd.nethp.model.center.export.service.DoctorRecommendExport;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.homepage.AsyncRecommendDoctorService;
import com.jd.newnethp.diag.front.center.service.patient.surveyplan.impl.PatientSurveyPlanServiceImpl;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;

/**
 * 异步推荐医生及医生信息获取相关接口
 * @author chenweixu3
 * @date 2022/6/7 2:30 PM
 **/
@Service
public class AsyncRecommendDoctorServiceImpl implements AsyncRecommendDoctorService {

    private final static Logger logger = LogUtil.getLogger(PatientSurveyPlanServiceImpl.class);
    private final static String OUT_PATIENT_HALL = "outPatientHall";

    @Autowired
    private DoctorRecommendExport doctorRecommendExport;
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Override
    @Async("pageDisplayThreadPoolTaskExecutor")
    public Future<Boolean> recommendDoctor(String logId, String sceneCode, Map paramJson, ConcurrentHashMap<String, List<DoctorRecommendRankDTO>> map) {
        logger.debug("AsyncRecommendDoctorServiceImpl#recommendDoctor -> sceneCode={}, paramJson={}", sceneCode, JsonUtil.toJSONString(paramJson));
        if (StringUtil.isBlank(sceneCode) || Objects.isNull(paramJson) || map == null) {
            logger.info("AsyncRecommendDoctorServiceImpl#recommendDoctor -> 参数错误 sceneCode={}, paramJson={}, map={}", sceneCode, JsonUtil.toJSONString(paramJson), JsonUtil.toJSONString(map));
            return new AsyncResult<>(true);
        }
        try {
            // 设置traceId
            MDC.put(SystemConstant.RX_LOGID, logId);
            boolean isGetDoc = false;
            logger.info("AsyncRecommendDoctorServiceImpl#recommendDoctor -> doctorRecommendExport.doctorRecommend sceneCode={}, paramJson={}", sceneCode, JsonUtil.toJSONString(paramJson));
            Result<List<DoctorRecommendRankDTO>> listResult = doctorRecommendExport.doctorRecommend(sceneCode, paramJson);
            logger.info("AsyncRecommendDoctorServiceImpl#recommendDoctor -> doctorRecommendExport.doctorRecommend result={}", JsonUtil.toJSONString(listResult));
            if (listResult != null && BusinessErrorCode.SUCCESS.getCode().equals(listResult.getCode()) && CollectionUtil.isNotEmpty(listResult.getData())) {
                map.put(sceneCode, listResult.getData());
                isGetDoc = true;
            }
            // 针对门诊大厅推荐医生特殊处理：当日若获取不到推荐的医生则再次请求获取+1日的推荐医生
            if (OUT_PATIENT_HALL.equals(sceneCode) && !isGetDoc) {
                if (!Objects.isNull(paramJson.get("appointTime"))) {
                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
                    Date date = simpleDateFormat.parse(paramJson.get("appointTime").toString());
                    Calendar calendar = Calendar.getInstance();
                    calendar.setTime(date);
                    calendar.add(Calendar.DATE, 1);
                    String plusOneDay = simpleDateFormat.format(calendar.getTime());
                    if (StringUtil.isNotBlank(plusOneDay)) {
                        paramJson.put("appointTime", plusOneDay);
                        Result<List<DoctorRecommendRankDTO>> listResult2 = doctorRecommendExport.doctorRecommend(sceneCode, paramJson);
                        if (listResult2 != null && BusinessErrorCode.SUCCESS.getCode().equals(listResult2.getCode()) && CollectionUtil.isNotEmpty(listResult2.getData())) {
                            map.put(sceneCode, listResult2.getData());
                        }
                    }
                }
            }
            return new AsyncResult<>(true);
        } catch (Exception e) {
            logger.error("AsyncRecommendDoctorServiceImpl#recommendDoctor -> 执行异常", e);
            return new AsyncResult<>(false);
        } finally {
            MDC.put(SystemConstant.RX_LOGID, null);
        }
    }

    @Override
    public Future<Boolean> getHospitalDocs(String logId, DoctorListParamDTO doctorListParamDTO, Integer pageIndex, Integer pageSize, ConcurrentHashMap<Long, DoctorForPageDTO> hospitalDocsMap) {
        logger.debug("AsyncRecommendDoctorServiceImpl#getHospitalDocs -> doctorListParamDTO={}, pageIndex={}, pageSize={}", JsonUtil.toJSONString(doctorListParamDTO), pageIndex, pageSize);
        if (Objects.isNull(doctorListParamDTO) || pageIndex == null || pageSize == null || hospitalDocsMap == null) {
            logger.info("AsyncRecommendDoctorServiceImpl#getHospitalDocs -> 参数错误 doctorListParamDTO={}, pageIndex={}, pageSize={}", JsonUtil.toJSONString(doctorListParamDTO), pageIndex, pageSize);
            return new AsyncResult<>(true);
        }
        try {
            // 设置traceId
            MDC.put(SystemConstant.RX_LOGID, logId);
            DoctorForPageDTO doctorForPageDTO = doctorSearchRpc.searchDoctorList(doctorListParamDTO, pageIndex, pageSize);
            if (doctorForPageDTO != null) {
                hospitalDocsMap.put(doctorListParamDTO.getHospitalId(), doctorForPageDTO);
            }
            return new AsyncResult<>(true);
        } catch (Exception e) {
            logger.error("AsyncRecommendDoctorServiceImpl#getHospitalDocs -> 执行异常", e);
            return new AsyncResult<>(false);
        } finally {
            MDC.put(SystemConstant.RX_LOGID, null);
        }
    }

}