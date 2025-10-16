package com.jd.newnethp.diag.front.center.service.diaglist.dto;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.export.dto.param.DiagOrderListParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.ButtonBaseConfig;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2023/7/31 20:32
 */
public class BuildButtonParam {
    /**
     * 返回数据实体
     */
    private DiagOrderListItemResult diagOrderListItemResult;
    /**
     * 按钮基础配置
     */
    private ButtonBaseConfig buttonBaseConfig;
    /**
     * 按钮跳转链接
     */
    private JSONObject jumpUrlConfigJson;
    /**
     * 订单数据信息
     */
    private JSONObject paramJsonObj;
    /**
     * 请求参数
     */
    private DiagOrderListParam requestParam;

    public DiagOrderListItemResult getDiagOrderListItemResult() {
        return diagOrderListItemResult;
    }

    public void setDiagOrderListItemResult(DiagOrderListItemResult diagOrderListItemResult) {
        this.diagOrderListItemResult = diagOrderListItemResult;
    }

    public ButtonBaseConfig getButtonBaseConfig() {
        return buttonBaseConfig;
    }

    public void setButtonBaseConfig(ButtonBaseConfig buttonBaseConfig) {
        this.buttonBaseConfig = buttonBaseConfig;
    }

    public JSONObject getJumpUrlConfigJson() {
        return jumpUrlConfigJson;
    }

    public void setJumpUrlConfigJson(JSONObject jumpUrlConfigJson) {
        this.jumpUrlConfigJson = jumpUrlConfigJson;
    }

    public JSONObject getParamJsonObj() {
        return paramJsonObj;
    }

    public void setParamJsonObj(JSONObject paramJsonObj) {
        this.paramJsonObj = paramJsonObj;
    }

    public DiagOrderListParam getRequestParam() {
        return requestParam;
    }

    public void setRequestParam(DiagOrderListParam requestParam) {
        this.requestParam = requestParam;
    }
}
