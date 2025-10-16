package com.jd.newnethp.diag.front.center.service.commonlist;

import com.jd.newnethp.diag.front.center.service.commonlist.constants.BusinessLineEnum;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;

import java.util.List;

/**
 * 通用列表查询
 */
public interface CommonListQuery {

    /**
     * 列表查询
     * @param context 前端入参
     * @param businessLineEnum 业务线枚举
     * @return
     */
    List queryList(ListBaseContext context, BusinessLineEnum businessLineEnum);

}