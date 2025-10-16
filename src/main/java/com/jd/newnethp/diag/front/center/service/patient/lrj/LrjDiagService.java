package com.jd.newnethp.diag.front.center.service.patient.lrj;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.QuickVideoDiagDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.lrj.dto.DiagOrderListDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.lrj.dto.GetDiagDetailByIdDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.lrj.param.DiagOrderListExportParam;
import com.jd.newnethp.diag.patient.center.export.core.dto.QuickVideoDiagExportParam;

import java.util.List;
import java.util.Map;

/**
 * 老人机问诊服务
 *
 * @author xuheng21
 * @date 2019-11-19 17:16
 */
public interface LrjDiagService {

    /**
     * 老人机，子女端获取老人问诊列表
     *
     * @param map
     * @param diagOrderListExportParam
     * @return
     */
    List<DiagOrderListDTO> listDiagByLrId(Map map, DiagOrderListExportParam diagOrderListExportParam);

    /**
     * 老人机，子女进入老人问诊
     *
     * @param map
     * @param diagId
     * @return
     */
    GetDiagDetailByIdDTO enterDiagByDiagId(Map map, Long diagId);

    /**
     * 急速视频服务
     * 1，当前用户有正在进行的问诊单，直接返回问诊单id
     * 2，如果没有正在进行的问诊单，下单
     * （
     * 整体流程：
     * 1、2  如上。
     * 3， 接收创单事件，记录呼叫次数，若有空闲医生 呼叫患者 呼叫医生。
     * 4， 医生空闲时触发。呼叫患者，呼叫医生
     * ）
     *
     * @param quickVideoDiagExportParam
     * @return
     */
    Result quickVideoDiag(QuickVideoDiagExportParam quickVideoDiagExportParam);

    /**
     *  一体机下单
     * @param jsonObject
     * @return
     */
    Result quickVideoAllInOne(JSONObject jsonObject,String userPin,String jdv);

    /**
     * 提单流程
     * 1，当前用户有正在进行的极速电话问诊单，直接返回问诊单id
     * 2，如果没有正在进行的极速电话问诊单，下单
     *
     * 呼叫流程：
     * 1、
     *
     * @param quickVideoDiagExportParam
     * @return
     */
    Result quickPhoneDiag(QuickVideoDiagExportParam quickVideoDiagExportParam);

    /**
     * 根据问诊单呼叫，在im页面时使用
     *
     * @param diagId
     * @param quickVideoDiagDTO
     * @return
     */
    Result callVideoByDiag(String userPin, Long diagId, QuickVideoDiagDTO quickVideoDiagDTO);

    /**
     * 患者挂断
     *
     * @param pin    用户pin
     * @param diagId 问诊单id
     * @return
     */
    Result patientHangUp(String pin, Long diagId);

    /**
     * 查询用户是否有进行中的会议
     * @param userPin
     * @return
     */
    Result hasProcessingConference(String userPin);
}
