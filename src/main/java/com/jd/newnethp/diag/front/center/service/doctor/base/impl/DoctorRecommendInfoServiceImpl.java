package com.jd.newnethp.diag.front.center.service.doctor.base.impl;

import com.jd.health.recommend.export.domain.DepartmentDoctorRecommend;
import com.jd.health.recommend.export.domain.DepartmentDoctorRecommendQuery;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.doctor.base.DoctorRecommendInfoService;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorRecommendRpc;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

/**
 * 推荐系统相关接口
 *
 * @author dupenglun
 * @date 2020-09-21 15:01
 */
@Service
public class DoctorRecommendInfoServiceImpl implements DoctorRecommendInfoService {

    /**
     * logger
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private DoctorRecommendRpc doctorRecommendRpc;

    @Resource
    private FloorElementService IMRecommendDoctor;

    @Resource
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;
    
    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Override
    public DepartmentDoctorRecommend getDepartmentDoctorRecommend(Long departId, Integer doctorNum) {
        logger.info("DoctorRecommendInfoServiceImpl-->getDepartmentDoctorRecommend, departId:{}, doctorNum:{}", departId,doctorNum);
        DepartmentDoctorRecommendQuery departmentDoctorRecommendQuery = new DepartmentDoctorRecommendQuery();
        departmentDoctorRecommendQuery.setDepartId(departId);
        departmentDoctorRecommendQuery.setDoctorNum(doctorNum);
        DepartmentDoctorRecommend departmentDoctorRecommend = doctorRecommendRpc.getDepartmentDoctorRecommend(departmentDoctorRecommendQuery);
        logger.info("DoctorRecommendInfoServiceImpl-->getDepartmentDoctorRecommend, departmentDoctorRecommend:{}", JsonUtil.toJSONString(departmentDoctorRecommend));
        return departmentDoctorRecommend;
    }

    @Override
    public DepartmentDoctorRecommend getDepartmentDoctorRecommendByPin(String userPin, Long departId, Integer doctorNum) {
        try {
            DepartmentDoctorRecommendQuery departmentDoctorRecommendQuery = new DepartmentDoctorRecommendQuery();
            departmentDoctorRecommendQuery.setPin(userPin);
            departmentDoctorRecommendQuery.setDepartId(departId);
            departmentDoctorRecommendQuery.setDoctorNum(doctorNum);
            return doctorRecommendRpc.getDepartmentDoctorRecommend(departmentDoctorRecommendQuery);
        } catch (Throwable e) {
            logger.error("DoctorRecommendInfoServiceImpl-->getDepartmentDoctorRecommendByPin", e);
            return null;
        }
    }

    @Override
    public List<Object> doctorServiceListDoctorRecommend(String userPin, Map map) {
        logger.info("PageIndexServiceImpl-->getPageFloorElement param:{}", JsonUtil.toJSONString(map));
        if(map.get("diagId") == null){
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        Long diagId = Long.valueOf(map.get("diagId").toString());
        DiagInfoDTO diagInfoDTO = diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(diagId, userPin);
        if(diagInfoDTO != null && diagInfoDTO.getReceptionSecondDepartmentCode() != null){
            map.put("secondDepartmentId", diagInfoDTO.getSecondDepartmentCode());
        }
        if(diagInfoDTO != null && diagInfoDTO.getReceptionFirstDepartmentCode() != null){
            map.put("firstDepartmentId", diagInfoDTO.getFirstDepartmentCode());
        }
        //展示5个本地医生+5个健康调理科室医生
        map.put("diagScene", "rbdLocalDoctor");
        map.put("patientId", diagInfoDTO.getPatientId());
        map.put("sceneCode", "followUpPrescriptionRecommendDoctor");
        CompletableFuture<Object> rbdLocalDoctorFuture = getDoctorListFuture(map);
        Map maprbd = new HashMap();
        maprbd.putAll(map);
        maprbd.put("diagScene", "rbdTLDoctor");
        CompletableFuture<Object> rbdTLDoctorFuture = getDoctorListFuture(maprbd);
        List<Object> doctorList = new ArrayList<>();
        try {
            doctorList.add(rbdLocalDoctorFuture.get());
            doctorList.add(rbdTLDoctorFuture.get());
        } catch (Throwable e) {
            logger.error("DoctorRecommendInfoServiceImpl->doctorServiceListDoctorRecommend,error", e);
        }
        return doctorList;
    }
    
    private CompletableFuture<Object> getDoctorListFuture(Map map){
        String logId = MDC.get(SystemConstant.RX_LOGID);
        String traceId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
        CompletableFuture<Object> future2 = CompletableFuture.supplyAsync(() -> {
            try{
                MDC.put(SystemConstant.RX_LOGID, logId);
                MDC.put(SystemConstant.NHP_TRACE_LOGID, traceId);
                return IMRecommendDoctor.getElement(map);
            }catch (BusinessException e) {
                logger.error("DoctorRecommendInfoServiceImpl->doctorServiceListDoctorRecommend,error", e);
                return null;
            }
        }, threadPoolTaskExecutor);
        return future2;
    }
}