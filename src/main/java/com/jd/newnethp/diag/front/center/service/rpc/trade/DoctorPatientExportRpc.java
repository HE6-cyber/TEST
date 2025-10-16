package com.jd.newnethp.diag.front.center.service.rpc.trade;

import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.identify.export.param.QueryDoctorPatientDiagParam;

import java.util.List;
import java.util.Map;

/**
 * 医患查问诊单信息
 *
 * @author pengdeman
 */
public interface DoctorPatientExportRpc {

    /**
     * 获取指定医患问诊单ID列表
     *
     * @param param 入参
     * @return 问诊单ID集合
     */
    List<Long> queryDiagIdList(QueryDoctorPatientDiagParam param);

    /**
     * 获取指定医患问诊单数据列表
     *
     * @param param 入参
     * @return 问诊单数据列表
     */
    List<Map<String, Object>> queryDiagInfoList(QueryDoctorPatientDiagParam param);

    /**
     * 查询诊后订单
     *
     * @param patientPin
     * @param doctorId
     * @return
     */
    List<Map<String, Object>> queryDiagAfterOrder(String patientPin, Long doctorId);


    /**
     * 查询诊后订单
     *
     * @param patientPin
     * @param doctorId
     * @return
     */
    List<DiagInfoDTO> queryDiagAfterOrderByDp(String patientPin, Long doctorId, String doctorPin);
}
