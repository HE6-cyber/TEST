package com.jd.newnethp.diag.front.center.service.rpc.mancenter.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.mancenter.MessageTemplateInfoExportRpc;
import com.jd.newnethp.diag.man.center.export.MessageTemplateInfoExport;
import com.jd.newnethp.diag.man.center.export.dto.MessageTemplateInfoDTO;
import com.jd.newnethp.diag.man.center.export.dto.TemplateInfoParam;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 消息配置
 *
 * @author zhaobaolin1
 * @date 2022-08-11 3:04 下午
 **/
@Service
public class MessageTemplateInfoExportRpcImpl implements MessageTemplateInfoExportRpc {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(MessageTemplateInfoExportRpcImpl.class);

    @Resource
    private MessageTemplateInfoExport messageTemplateInfoExport;

    @Override
    public List<MessageTemplateInfoDTO> queryOnline(TemplateInfoParam templateInfoParam){
        try {
            logger.info("MessageTemplateInfoExportRpcImpl->queryOnline,templateInfoParam={}", JsonUtil.toJSONString(templateInfoParam));
            JsfResult<List<MessageTemplateInfoDTO>> result = messageTemplateInfoExport.queryOnline(RxClientUtil.getRxClientDTO("queryOnline"), templateInfoParam);
            logger.info("MessageTemplateInfoExportRpcImpl->queryOnline,result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("MessageTemplateInfoExportRpcImpl->queryOnline,error", e);
        }
        throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);

    }

}
