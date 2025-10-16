package com.jd.newnethp.diag.front.center.service.rpc.doctor.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.doctor.monitor.server.export.dto.ActiveDoctorStatisticDTO;
import com.jd.nethp.doctor.monitor.server.export.service.ActiveDoctorExport;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.ActiveDoctorExportRpc;
import com.jd.ump.profiler.CallerInfo;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 请填写类的描述
 *
 * @author liujiangshan1
 * @date 2022-07-04 18:40
 */
@Service
public class ActiveDoctorExportRpcImpl implements ActiveDoctorExportRpc {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private ActiveDoctorExport activeDoctorExport;

    @Override
    public Map<Long, Boolean> queryDcotorActive(List<Long> doctorIdList) {
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.DOCTOR_PART_TIME_ACTIVE_QUERY_RPC);
        try {

            logger.info("ActiveDoctorExportRpcImpl-getDoctorScheduleList,rpc call before,param:{}", JsonUtil.toJSONString(doctorIdList));
            Result<List<ActiveDoctorStatisticDTO>> result= activeDoctorExport.getActiveDoctorStatisticalDTOByDocIds(doctorIdList);
            logger.info("ActiveDoctorExportRpcImpl-getDoctorScheduleList,rpc call after,result: {}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) &&  Objects.nonNull(result.getData())) {
                return result.getData().stream().collect(Collectors.toMap(item->{return item.getDoctorId();}, item->{return item.getOnlineStatus();},(k1,k2)->{return k1;}));
            }
        } catch (Exception e) {
            logger.error("ActiveDoctorExportRpcImpl-getDoctorScheduleList,rpc cal error", e);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }

    /**
     * 查询兼职医生是否在线
     * @param doctorId
     * @return
     */
    @Override
    public Boolean getActiveDoctorStatisticalDTOByDocId(Long doctorId) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("front.rpc.doctor.impl.ActiveDoctorExportRpcImpl.getActiveDoctorStatisticalDTOByDocId");
        try {

            logger.info("ActiveDoctorExportRpcImpl-getActiveDoctorStatisticalDTOByDocId,rpc call before,param:{}", doctorId);
            Result<ActiveDoctorStatisticDTO> result= activeDoctorExport.getActiveDoctorStatisticalDTOByDocId(doctorId);
            logger.info("ActiveDoctorExportRpcImpl-getActiveDoctorStatisticalDTOByDocId,rpc call after,result: {}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) &&  Objects.nonNull(result.getData())) {
                ActiveDoctorStatisticDTO activeDoctorStatisticDTO = result.getData();
                return activeDoctorStatisticDTO.getOnlineStatus();
            }
        } catch (Exception e) {
            logger.error("ActiveDoctorExportRpcImpl-getActiveDoctorStatisticalDTOByDocId,rpc cal error", e);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }

}
