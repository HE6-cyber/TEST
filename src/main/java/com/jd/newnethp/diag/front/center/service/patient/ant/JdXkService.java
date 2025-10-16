package com.jd.newnethp.diag.front.center.service.patient.ant;

import com.jd.newnethp.diag.front.center.service.patient.ant.vo.AntRequestVo;

/**
 * @author wangmeng247
 * @date 2019/12/16 10:20:12
 */
public interface JdXkService {
    /**
     * 获取推广链接
     * @param antRequestVo
     * @return
     */
    String getSkuClickUrl(AntRequestVo antRequestVo);
}
