package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.patient.im.ImService;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * 组装问诊单信息
 *
 * @author zhaobaolin1
 * @date 2021-11-01 9:15 上午
 **/
@Service("pageSupportIMarkPatientReadInit")
public class PageSupportMarkPatientReadInitServiceImpl implements PageSupportInitData {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportMarkPatientReadInitServiceImpl.class);

    /**
     * ImService
     */
    @Autowired
    private ImService imService;


    @Override
    public void initData(PageSupportContext pageSupportContext) {
        DiagInfoDTO diagInfoDTO = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, DiagInfoDTO.class);
        if(diagInfoDTO == null){
            logger.info("PageSupportImMessageInitServiceImpl->initData,未获取到问诊单信息");
            return;
        }
        NethpDiagInfo nethpDiagInfo = new NethpDiagInfo();
        BeanUtil.copyProperties(diagInfoDTO, nethpDiagInfo);
        imService.markPatientRead(nethpDiagInfo, StringUtil.isNotBlank(nethpDiagInfo.getGid()) ? nethpDiagInfo.getGid() : nethpDiagInfo.getSid());
    }
}
