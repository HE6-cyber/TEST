package com.jd.newnethp.diag.front.center.service.rpc.mancenter;

import com.jd.newnethp.diag.man.center.export.dto.MessageTemplateInfoDTO;
import com.jd.newnethp.diag.man.center.export.dto.TemplateInfoParam;

import java.util.List;

/**
 * 消息配置
 *
 * @author zhaobaolin1
 * @date 2022-08-11 3:03 下午
 **/
public interface MessageTemplateInfoExportRpc {


    /**
     * 查询上架接口
     * @param templateInfoParam
     * @return
     */
    List<MessageTemplateInfoDTO> queryOnline(TemplateInfoParam templateInfoParam);
}
