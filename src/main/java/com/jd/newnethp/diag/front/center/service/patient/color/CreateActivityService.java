package com.jd.newnethp.diag.front.center.service.patient.color;

import com.jd.newnethp.diag.front.center.export.dto.param.CreateActivityParam;
import org.springframework.validation.annotation.Validated;

/**
 * @Description: 活动创建统一接口
 * @Author liuxiaoye9
 * @Date 2024/09/10 11:27 上午
 */
@Validated
public interface CreateActivityService {

    /**
     * 创建用户活动
     * @param createActivityParam 页面来源、患者pin、租户
     * @return
     */
    boolean createActivity( CreateActivityParam createActivityParam);

}
