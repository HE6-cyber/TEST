package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.rpc.review.MessageSendExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 组装问诊单信息
 *  依赖的bean ：  pageSupportDiagInfoInit
 * @author zhaobaolin1
 * @date 2021-11-01 9:15 上午
 **/
@Service("pageSupportMessageSendResultInit")
public class PageSupportMessageSendResultInitServiceImpl implements PageSupportInitData {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportMessageSendResultInitServiceImpl.class);

    @Autowired
    private MessageSendExportRpc messageSendExportRpc;

    @Override
    public void initData(PageSupportContext pageSupportContext) {
        DiagInfoDTO diagInfoDTO = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, DiagInfoDTO.class);
        Long supplementButtonCountDownTime = 0L;
        if(diagInfoDTO != null) {
            //获取消息发送时间
            Long supplementButtonSentTime = messageSendExportRpc.getSupplementButtonSentTime(diagInfoDTO.getPlatformDiagId());
            if (supplementButtonSentTime != null) {
                long nowTime = System.currentTimeMillis();
                supplementButtonCountDownTime = 30 - (nowTime - supplementButtonSentTime)/1000;
            }
        }
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_SUPPLEMENT_BUTTON_COUNT_DOWN_TIME, supplementButtonCountDownTime);
    }
}
