package com.jd.newnethp.diag.front.center.service.rpc.content.impl;

import com.alibaba.fastjson.JSON;
import com.jd.cmp.soa.ugc.common.JsfResult;
import com.jd.cmp.soa.ugc.common.Pagination;
import com.jd.cmp.soa.ugc.dto.ContentDTO;
import com.jd.cmp.soa.ugc.param.ContentParam;
import com.jd.cmp.soa.ugc.service.content.ContentExportService;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.newnethp.diag.front.center.service.rpc.content.ContentExportServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @className: ContentExportServiceRpcImpl
 * @description: 内容中台
 * @author: guoyi11
 * @date: 2023/12/25
 **/
@Slf4j
@Service
public class ContentExportServiceRpcImpl implements ContentExportServiceRpc {

    @Autowired
    private ContentExportService contentExportService;


    @Override
    @JProfiler(jKey = "rpc.ContentExportServiceRpc.queryContentByIds",mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<ContentDTO> queryContentByIds(ContentParam contentParam) {
        log.info("ContentExportServiceRpcImpl-queryContentByIds-request={}", JSON.toJSONString(contentParam));
        JsfResult<List<ContentDTO>> jsfResult = contentExportService.queryContentByIds(contentParam);
        log.info("ContentExportServiceRpcImpl-queryContentByIds-rpc-resp={}", JSON.toJSONString(jsfResult));
        if (null != jsfResult && jsfResult.isSuccess()){
            return jsfResult.getData();
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.ContentExportServiceRpc.queryContentById",mState = {JProEnum.TP, JProEnum.FunctionError})
    public ContentDTO queryContentById(ContentParam contentParam) {
        try {
            log.info("ContentExportServiceRpcImpl#queryContentById -> contentParam={}", JSON.toJSONString(contentParam));
            JsfResult<ContentDTO> jsfResult = contentExportService.queryContentById(contentParam);
            log.info("ContentExportServiceRpcImpl#queryContentById -> jsfResult={}", JSON.toJSONString(jsfResult));
            if (null != jsfResult && jsfResult.isSuccess()) {
                return jsfResult.getData();
            }
        } catch (Throwable t) {
            log.error("ContentExportServiceRpcImpl#queryContentById -> has error", t);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.ContentExportServiceRpc.queryContents",mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<ContentDTO> queryContents(ContentParam contentParam) {
        try {
            log.info("ContentExportServiceRpcImpl#queryContents -> contentParam={}", JSON.toJSONString(contentParam));
            JsfResult<Pagination<ContentDTO>> jsfResult = contentExportService.queryContents(contentParam);
            log.info("ContentExportServiceRpcImpl#queryContents -> jsfResult={}", JSON.toJSONString(jsfResult));
            if (null != jsfResult && jsfResult.isSuccess()) {
                return jsfResult.getData();
            }
        } catch (Throwable t) {
            log.error("ContentExportServiceRpcImpl#queryContents -> has error", t);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

}