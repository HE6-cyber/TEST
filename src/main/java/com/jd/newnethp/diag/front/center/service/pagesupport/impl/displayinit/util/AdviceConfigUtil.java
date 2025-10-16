package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.util;

import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.AdviceConfigEnumCollection;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;

import java.util.Objects;

/**
 * 操作工具类
 * 配置位过滤工具
 * @author zhangkai317
 * 2022年07月25日19:36:41
 */
public final class AdviceConfigUtil {

    /**
     * 校验配置是否符合预期
     * @param pageDisplayContext
     * @return
     */
    public static boolean checkConfig(PageDisplayContext pageDisplayContext){
        AdviceAssociateDTO adviceAssociateDTO = pageDisplayContext.find(PageDisplayConstant.CONTEXT_PARAM_ADVICE_CONFIG, AdviceAssociateDTO.class);
        if(Objects.isNull(adviceAssociateDTO)){
            return false;
        }
        return Objects.equals(AdviceConfigEnumCollection.ConfigLocationEnum.TWO_IN_ONE.getType(),adviceAssociateDTO.getConfigLocation());
    }
}
