package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.newnethp.diag.common.exchange.service.beneficial.BeneficialJdPlus;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @Author zhangqi1011
 * @Date 2022/9/5 15:52
 * @PackageName:com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata
 * @ClassName: PageSupportJdPlusBeneficialServiceImpl
 * @Description: 页面支撑 数据初始化-PLUS权益信息
 * @Version 1.0
 */
@Slf4j
@Service("pageSupportJdPlusBeneficial")
public class PageSupportJdPlusBeneficialServiceImpl implements PageSupportInitData{

    /**
     * beneficialJdPlusExportServiceRpc
     * 获取jd-plus 权益次数rpc
     */
    @Resource
    private BeneficialJdPlus beneficialJdPlus;

    /**
     * 初始化数据
     *
     * @param pageSupportContext
     */
    @Override
    public void initData(PageSupportContext pageSupportContext) {
        Integer jdPlusBeneficialSurplusCount = beneficialJdPlus.getJdPlusBeneficialSurplusCount(pageSupportContext.getUserPin());
        pageSupportContext.put(PageSupportConstant.PLUS_BENEFICIAL_REMAIN, jdPlusBeneficialSurplusCount);
    }
}
