package com.jd.newnethp.diag.front.center.service.rpc.diagin;

import com.jd.newnethp.in.diag.export.im.dto.*;

import java.util.List;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/6/28 14:35
 */
public interface ImDiagQueryExportRpc {

    List<CurrentContentDTO> queryPatientNewMessage(String userPin, List sidList);

    List<CurrentContentDTO> queryRecentUserSession(String userPin);

    /**
     * 查询会话中的图片信息
     * @return
     */
    List<ImPictureDTO> getImPic(ImPicLimit imPicLimit);

    /**
     * 根据条件查询会话数据
     */
    List<CurrentContentDTO> queryCurrentSessionList(CurrentParamLimitDTO currentParamLimitDTO);

    /**
     * 查患者档案对应的最新会话信息
     * @param userPin
     * @param doctorPin
     * @param pidList
     * @return
     */
    PidDpinNewDTO getBatchRelation(String userPin,String doctorPin,List<Long> pidList);

}