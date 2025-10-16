package com.jd.newnethp.diag.front.center.service.pagesupport;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;

/**
 * pageDisplay配置
 * @author zhangkai317
 */
public interface PageSupportHandle {
    /**
     * 获取核心配置
     * @param key
     * @return
     */
    JSONObject getDoctorPatientDiagComponent(String key);

    /**
     * 获取全配置
     * @return
     */
    BusinessConfig getAllConfig();

    /**
     * 获取jsltKey
     * @return
     */
    String getJsltStr(String pageId);

    enum ResultScriptType{
        RESULT_SCRIPT_TYPE_JSLT(1,"jslt脚本"),
        ;

        private final Integer type;

        private final String desc;

        ResultScriptType(Integer type, String desc) {
            this.type = type;
            this.desc = desc;
        }

        public Integer getType() {
            return type;
        }

        public String getDesc() {
            return desc;
        }

    }
}
