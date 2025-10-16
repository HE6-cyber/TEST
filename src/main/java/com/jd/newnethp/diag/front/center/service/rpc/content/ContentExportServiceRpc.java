package com.jd.newnethp.diag.front.center.service.rpc.content;

import com.jd.cmp.soa.ugc.common.Pagination;
import com.jd.cmp.soa.ugc.dto.ContentDTO;
import com.jd.cmp.soa.ugc.param.ContentParam;

import java.util.List;

/**
 * @className: ContentExportServiceRpc
 * @description: 内容中台
 * @author: guoyi11
 * @date: 2023/12/25
 **/
public interface ContentExportServiceRpc {

    /**
     * 内容ids查询(C端消费场景，需过滤上下线状态)
     * @param contentParam
     * @return
     */
    List<ContentDTO> queryContentByIds(ContentParam contentParam);

    /**
     * 内容id查询(C端消费场景，需过滤上下线状态)
     * @param contentParam
     * @return
     */
    ContentDTO queryContentById(ContentParam contentParam);

    /**
     * 获取文章
     * @param contentParam
     * @return
     */
    Pagination<ContentDTO> queryContents(ContentParam contentParam);

}