package com.jd.newnethp.diag.front.center.service.rpc.doctor;

import com.jd.nethp.rx.doctor.export.dto.RxDetailDTO;
import com.jd.nethp.rx.doctor.export.jd.dto.RxInfoDTO;
import com.jd.nethp.rx.doctor.export.param.*;

import java.util.List;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/6/28 21:29
 */
public interface RxCenterDoctorExportServiceRpc {

    Boolean applyOpenRxEnable(String doctorPin, Long patientId);

    /**
     * 根据问诊单ID查询处方信息
     * @param qeQueryParam
     * @return
     * {
     *     "code": "0000",
     *     "data": [
     *         {
     *             "rxInfoDTO": {
     *                 "deleteRx": false,
     *                 "disease": "[{\"diseaseId\":80241,\"icd\":\"M10.991\",\"name\":\"痛风\"}]",
     *                 "imLongRx": false,
     *                 "rxId": 125601228615027,
     *                 "rxStatus": 6
     *             }
     *         }
     *     ],
     *     "msg": "OK",
     *     "success": true
     * }
     */
    List<RxDetailDTO> findRxInfoByDiagId(RxQueryParam qeQueryParam);

    /**
     * 根据问诊单id查询处方信息，AppName为新的
     * @param qeQueryParam
     * @return
     */
    List<RxDetailDTO> newFindRxInfoByDiagId(RxQueryParam qeQueryParam);
    /**
     * 查询处方信息
     * @return
     */
    RxInfoDTO findRxDetailByRxId(QueryRxInfoParam queryRxInfoParam);

    List<RxDetailDTO> listRxInfoByParentRxId(Long rxId);

    List<RxDetailDTO> listRxInfoByRxId(RxInfoParam rxInfoParam);

    /**
     * 根据问诊单ID查询处方信息
     * @param diagId
     * @param doctorPin
     * @return
     */
    List<com.jd.nethp.rx.doctor.export.dto.RxInfoDTO> findRxInfoListByDiagId(Long diagId, String doctorPin);

    /**
     * 通过处方id查询处方信息
     *
     * @param rxId 处方id
     * @return 处方信息
     */
    com.jd.nethp.rx.doctor.export.dto.RxInfoDTO findRxInfoByRxId (Long rxId);

    /**
     * 处方页面支撑
     * @param pageSupportParam
     * @return
     */
    Object pageSupport (PageSupportParam pageSupportParam);

    /**
     * 根据问诊单id查询处方是否存在草稿方
     * @param querySaveRxParam
     * @return
     */
    Boolean querySaveRxInfoByDiagId(QuerySaveRxParam querySaveRxParam);

}
