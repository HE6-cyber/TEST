package com.jd.newnethp.diag.front.center.service.validate;

import java.util.Map;

/**
 * 检验参数接口
 * @author pengdeman
 */
public interface ValidateParameterService {

    /**
     * 校验参数方法
     *
     * @param map 入参
     * @return 校验结果
     */
    boolean validateParameter(Map map);
}
