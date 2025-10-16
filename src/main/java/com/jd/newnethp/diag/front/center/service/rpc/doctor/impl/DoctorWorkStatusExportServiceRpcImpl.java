package com.jd.newnethp.diag.front.center.service.rpc.doctor.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.components.zootopia.joy.export.domain.CommonParam;
import com.jd.nethp.doctor.side.front.export.doctorworkstatus.dto.DoctorWorkStatusDTO;
import com.jd.nethp.doctor.side.front.export.doctorworkstatus.service.jsf.DoctorWorkStatusExportService;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorWorkStatusExportServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.nethp.doctor.diag.client.doctorstatus.dto.BusyIdleDto;
import com.jdh.nethp.doctor.diag.client.doctorstatus.param.BusyIdleParam;
import com.jdh.nethp.doctor.diag.client.doctorstatus.service.DoctorBusyIdleStatusClient;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 请填写类的描述
 *
 * @author liujiangshan1
 * @date 2022-07-05 11:27
 */
@Service
public class DoctorWorkStatusExportServiceRpcImpl implements DoctorWorkStatusExportServiceRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private DoctorWorkStatusExportService doctorWorkStatusExportService;

    /**
     * 查询医生的忙碌状态
     */
    @Autowired
    private DoctorBusyIdleStatusClient doctorBusyIdleStatusClient;

    @Override
    @JProfiler(jKey = "rpc.DoctorWorkStatusExportService.batchQueryDoctorWorkStatusByDocId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Map<Long, Boolean> queryDcotorActive(List<Long> doctorIdList) {
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.DOCTOR_FULL_TIME_ACTIVE_QUERY_RPC);
        try {

            logger.info("DoctorWorkStatusExportServiceRpcImpl-queryDcotorActive,rpc call before,param:{}", JsonUtil.toJSONString(doctorIdList));
            JsfResult<List<DoctorWorkStatusDTO>> result= doctorWorkStatusExportService.batchQueryDoctorWorkStatusByDocId(new HashSet<>(doctorIdList));
            logger.info("DoctorWorkStatusExportServiceRpcImpl-queryDcotorActive,rpc call after,result: {}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) &&  Objects.nonNull(result.getData())) {
                return result.getData().stream().collect(Collectors.toMap(item->{return item.getDoctorId();}, item->{return Integer.valueOf(1).equals(item.getWorkStatus());},(k1, k2)->{return k1;}));
            }
        } catch (Exception e) {
            logger.error("DoctorWorkStatusExportServiceRpcImpl-queryDcotorActive,rpc cal error", e);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return new HashMap<>(0);
    }

    /**
     * 查当前时间医生是否处于忙碌状态
     * @param busyIdleParam 医生pin
     * @return
     */
    @Override
    public BusyIdleDto queryDoctorBusyStatus(BusyIdleParam busyIdleParam) {
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.DOCTOR_BUSY_STATUS_QUERY_RPC);
        try {
            logger.info("DoctorWorkStatusExportServiceRpcImpl-queryDoctorBusyStatus,rpc call before,param:{}", JsonUtil.toJSONString(busyIdleParam));
            CommonParam commonParam = new CommonParam();
            commonParam.setAppName(FrontConstant.JDOS_APP_NAME);
            JsfResult<BusyIdleDto> result = doctorBusyIdleStatusClient.queryDoctorBusyIdleCurrentStatus(commonParam,busyIdleParam);
            logger.info("DoctorWorkStatusExportServiceRpcImpl-queryDoctorBusyStatus,rpc call after,result: {}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) &&  Objects.nonNull(result.getData())) {
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("DoctorWorkStatusExportServiceRpcImpl-queryDoctorBusyStatus,rpc cal error", e);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return new BusyIdleDto();
    }

    /**
     * 查询当天医生的忙碌时段
     * @param busyIdleParam 医生pin
     * @return
     */
    @Override
    public BusyIdleDto queryDoctorCurrentBusyTime(BusyIdleParam busyIdleParam) {
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.QUERYDOCTORCURRENTBUSYTIME_RPC);
        try {
            logger.info("DoctorWorkStatusExportServiceRpcImpl-queryDoctorCurrentBusyTime,rpc call before,param:{}", JsonUtil.toJSONString(busyIdleParam));
            CommonParam commonParam = new CommonParam();
            commonParam.setAppName(FrontConstant.JDOS_APP_NAME);
            JsfResult<BusyIdleDto> result = doctorBusyIdleStatusClient.queryDoctorCurrentBusyTime(commonParam,busyIdleParam);
            logger.info("DoctorWorkStatusExportServiceRpcImpl-queryDoctorCurrentBusyTime,rpc call after,result: {}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) &&  Objects.nonNull(result.getData())) {
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("DoctorWorkStatusExportServiceRpcImpl-queryDoctorCurrentBusyTime,rpc cal error", e);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return new BusyIdleDto();
    }

    /**
     * 根据医生列表批量查询当前的忙碌状态。
     * @param busyIdleParamList 包含医生信息的参数列表。
     * @return 医生忙闲状态的DTO列表。
     */
    @Override
    public List<BusyIdleDto> queryDoctorBusyIdleCurrentStatusByList(List<BusyIdleParam> busyIdleParamList) {
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.QUERYDOCTORCURRENTBUSYTIME_RPC);
        try {
            logger.info("DoctorWorkStatusExportServiceRpcImpl-queryDoctorBusyIdleCurrentStatusByList,rpc call before,busyIdleParamList:{}", JsonUtil.toJSONString(busyIdleParamList));
            CommonParam commonParam = new CommonParam();
            commonParam.setAppName(FrontConstant.JDOS_APP_NAME);
            JsfResult<List<BusyIdleDto>> result = doctorBusyIdleStatusClient.queryDoctorBusyIdleCurrentStatusByList(commonParam,busyIdleParamList);
            logger.info("DoctorWorkStatusExportServiceRpcImpl-queryDoctorBusyIdleCurrentStatusByList,rpc call after,result: {}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) &&  Objects.nonNull(result.getData())) {
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("DoctorWorkStatusExportServiceRpcImpl-queryDoctorBusyIdleCurrentStatusByList,rpc cal error", e);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return new ArrayList<>();
    }

}
