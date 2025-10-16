package com.jd.newnethp.diag.front.center.service.patient.lrj.rpc;


import com.jd.newnethp.diag.front.center.export.patient.gw.lrj.dto.DiagOrderListDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.lrj.dto.GetDiagDetailByIdDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.lrj.param.DiagOrderListExportParam;
import com.jd.newnethp.diag.front.center.service.patient.lrj.domain.QuickVideoDiag;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO;

import java.util.List;

/**
 * 老人机 问诊rpc
 *
 * @author xuheng21
 * @date 2019-11-20 16:13
 */
public interface LrjDiagRpc {

    /**
     * @param diagOrderListExportParam
     * @return
     */
    List<DiagOrderListDTO> showDiagListByParam(DiagOrderListExportParam diagOrderListExportParam);

    /**
     * 有pin有diagId进入问诊
     * @param userPin
     * @param diagId
     * @return
     */
    GetDiagDetailByIdDTO enterDiagHaveDiagIdPin(String userPin, Long diagId);

    /**
     * 查询指定问诊单类型进行中的问诊单
     * @param userPin
     * @return
     */
    List<DiagInfoDTO> getDiagInfoUnFinishedByUserPin(String userPin, List<Integer> diagTypes);

    /**
     * 获取问诊中的急速视频的问诊单
     *
     * @param userPin 用户pin
     * @return
     */
    QuickVideoDiag getQuickVideoDiagId(String userPin);

    /**
     * 获取问诊中的急速视频的问诊单
     *
     * @param userPin
     * @return
     */
    QuickVideoDiag getQuickPhoneDiagId(String userPin);
}
