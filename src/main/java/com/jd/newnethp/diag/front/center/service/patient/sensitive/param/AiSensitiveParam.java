package com.jd.newnethp.diag.front.center.service.patient.sensitive.param;

import java.util.List;

/**
 * 请填写类的描述
 *
 * @author dupenglun
 * @date 2021-12-15 21:23
 */
public class AiSensitiveParam {

    /**
     * 来源
     */
    private String source;

    /**
     * 会话内容
     */
    private List<AiSensitiveDiagSessionParam> data;

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public List<AiSensitiveDiagSessionParam> getData() {
        return data;
    }

    public void setData(List<AiSensitiveDiagSessionParam> data) {
        this.data = data;
    }
}
