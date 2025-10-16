package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.ChatMessage;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 组装问诊单信息
 *
 * @author zhaobaolin1
 * @date 2021-11-01 9:15 上午
 **/
@Service("pageSupportHistoryMessageInit")
public class PageSupportHistoryMessageInitServiceImpl implements PageSupportInitData {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportHistoryMessageInitServiceImpl.class);

    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;

    @Override
    public void initData(PageSupportContext pageSupportContext) {
        DiagInfoDTO diagInfo = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, DiagInfoDTO.class);
        if(diagInfo == null){
            logger.info("PageSupportImMessageInitServiceImpl->initData,未获取到问诊单信息");
            return;
        }
        String sid = StringUtil.hasBlank(diagInfo.getSid()) ? diagInfo.getGid():diagInfo.getSid();
        List<ChatMessage> chatMessages = dongDongMessageExportRpc.queryHistoryMessageList(diagInfo.getUserPin(), sid, diagInfo.getTenantType());
        if(CollectionUtil.isEmpty(chatMessages)){
            logger.info("ButtonListServiceImpl-->isAskMessage,false");
            return;
        }
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_HISTORY_MESSAGE, chatMessages);
    }
}
