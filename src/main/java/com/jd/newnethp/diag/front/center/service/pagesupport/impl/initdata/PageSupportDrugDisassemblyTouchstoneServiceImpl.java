package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 药品拆零试金石
 * author zhangshaodi
 *
 * @date 2022/12/30 22:27
 */
@Service("pageSupportDrugDisassemblyTouchstoneInit")
public class PageSupportDrugDisassemblyTouchstoneServiceImpl implements PageSupportInitData {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private GrayscaleService grayscaleService;
    @Override
    public void initData(PageSupportContext pageSupportContext) {
        logger.info("PageSupportDrugDisassemblyTouchstoneServiceImpl pageSupportContext={}",JsonUtil.toJSONString(pageSupportContext));
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_DRUG_DISASSEMBLY_TOUCH_STONE, false);
        PageABTestDTO pageABTestDTO = new PageABTestDTO();
        pageABTestDTO.setPin(pageSupportContext.getUserPin());
        pageABTestDTO.setPageName("drugDisassemblyTouchstone");
        //试金石判断走新老页面
        PageTouchstoneResult result = grayscaleService.pageTouchstone(pageABTestDTO);
        logger.info("PageSupportDrugDisassemblyTouchstoneServiceImpl initModule userPin={},result={}",pageSupportContext.getUserPin(), JsonUtil.toJSONString(result));
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_DRUG_DISASSEMBLY_TOUCH_STONE, result.getGrayscaleResultBool());
    }
}
