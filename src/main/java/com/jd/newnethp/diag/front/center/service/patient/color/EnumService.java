package com.jd.newnethp.diag.front.center.service.patient.color;

import java.util.Map;

/**
 * 枚举服务
 * author zhangshaodi
 *
 * @date 2021/12/24 16:43
 */
public interface EnumService {
    /**
     * 获取枚举详情
     * @param enumType
     * @return
     */
    Map<String,Map<String,String>> getEnumDetail(String enumType);
}
