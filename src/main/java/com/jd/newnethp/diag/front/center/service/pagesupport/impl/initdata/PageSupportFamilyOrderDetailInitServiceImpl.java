package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

/**
 * 主站订单详情页立即使用按钮
 *
 * @author fangyunzhe
 * @date 2022/10/12 10:57
 **/
@Service("pageSupportFamilyOrderDetailInit")
public class PageSupportFamilyOrderDetailInitServiceImpl implements PageSupportInitData {

    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportFamilyOrderDetailInitServiceImpl.class);

    /**
     * 初始化数据
     *
     * @param pageSupportContext
     */
    @Override
    public void initData(PageSupportContext pageSupportContext) {
        DiagInfoDTO diagInfo = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, DiagInfoDTO.class);
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_LONG_IMAGE_TEXT_DIAG_SCENE, diagInfo.getInnerBusinessDataInfo().getSceneCode());
    }
}
