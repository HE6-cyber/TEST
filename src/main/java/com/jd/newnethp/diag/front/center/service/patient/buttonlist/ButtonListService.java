package com.jd.newnethp.diag.front.center.service.patient.buttonlist;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.export.dto.ButtonInfoDTO;
import com.jd.newnethp.diag.front.center.export.dto.param.SelectSubsequentVisitDataParam;

import java.util.List;
import java.util.Map;

/**
 * 描述 获取按钮
 * author zhangshaodi
 *
 * @date 2021/6/27 19:47
 */
public interface ButtonListService {
    /**
     * 有问诊单时获取
     * @param diagId
     * @param userPin
     * @param page
     * @param channel
     * @return
     */
    Map<String,List<ButtonInfoDTO>> getButtonListByDiagId(Long diagId, String userPin, String page, String channel);

    /**
     * 无问诊单时获取
     * @param relationId
     * @param userPin
     * @param page
     * @param channel
     * @return
     */
    Map<String,List<ButtonInfoDTO>> getButtonListByRelationId(Long relationId, String userPin, String page, String channel);


    /**
     * 按钮操作
     * @return
     */
    Boolean buttonSynOperate(JSONObject bodyJson);

    /**
     * IM页-点击处方卡片【选择历史病情】按钮-弹出的复诊资料列表-选择某个复诊资料
     *
     * @param param 入参
     * @return 操作结果
     */
    Boolean selectSubsequentVisitData(SelectSubsequentVisitDataParam param);
}
