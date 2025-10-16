package com.jd.newnethp.diag.front.center.service.pagesupport;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;

import java.util.List;

/**
 * pageDisplay配置
 * @author zhangkai317
 */
public interface PageDisplayHandle {
    /**
     * 获取核心配置
     * @param key
     * @return
     */
    JSONObject getCoreConfig(String key);

    /**
     * 获取反参配置
     * @param key
     * @return
     */
    String getResultConfig(String key);

    /**
     * 补充配置
     * @param key
     * @return
     */
    BusinessConfig getSupplementConfig(String businessId);

    /**
     * 补充配置-json格式
     * @param businessId
     * @return
     */
    JSONObject getSupplementJsonConfig(String businessId);


    enum ResultType{
        RESULT_TYPE_MAP("Map","返回类型为map"),
        RESULT_TYPE_LIST("List","返回类型为List"),
        RESULT_TYPE_INTEGER("Integer","返回类型为Integer"),
        RESULT_TYPE_LONG("Long","返回类型为Long"),
        RESULT_TYPE_BOOLEAN("Boolean","返回类型为Boolean"),
        RESULT_TYPE_DOUBLE("Double","返回类型为Double"),
        RESULT_TYPE_FlOAT("Float","返回类型为Float"),
        RESULT_TYPE_STRING("String","返回类型为String"),
        RESULT_TYPE_BIG_DECIMAL("BigDecimal","返回类型为BigDecimal"),
        RESULT_TYPE_BIG_INTEGER("BigInteger","返回类型为BigInteger"),
        ;

        private final String name;

        private final String desc;

        ResultType(String name, String desc) {
            this.name = name;
            this.desc = desc;
        }

        public String getName() {
            return name;
        }

        public String getDesc() {
            return desc;
        }

    }
}
