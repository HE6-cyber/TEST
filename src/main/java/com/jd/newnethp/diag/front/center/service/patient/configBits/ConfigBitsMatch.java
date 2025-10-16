package com.jd.newnethp.diag.front.center.service.patient.configBits;

import java.io.Serializable;
import java.util.List;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/5/8 19:29
 */
public class ConfigBitsMatch implements Serializable {
    /**
     * 配置位id集合
     */
    private List<String> configBitIds;

    public List<String> getConfigBitIds() {
        return configBitIds;
    }

    public void setConfigBitIds(List<String> configBitIds) {
        this.configBitIds = configBitIds;
    }
}
