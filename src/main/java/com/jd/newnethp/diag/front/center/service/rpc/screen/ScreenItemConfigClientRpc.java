package com.jd.newnethp.diag.front.center.service.rpc.screen;

import com.jd.newnethp.diag.review.center.export.dto.ScreenItemQueryParam;
import com.jd.newnethp.diag.review.center.export.dto.ScreenItemUpdateParam;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenItemDTO;

/**
 * 流程基础信息和配置信息rpc
 *
 * @author zhangzhuo11
 * @date 2025/6/5 16:01
 */
public interface ScreenItemConfigClientRpc {

    ScreenItemDTO saveScreenItem(ScreenItemUpdateParam param);

    ScreenItemDTO queryScreenItemByItemId(ScreenItemQueryParam param);
}
