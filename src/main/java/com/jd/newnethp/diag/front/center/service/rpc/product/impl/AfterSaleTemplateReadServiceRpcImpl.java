package com.jd.newnethp.diag.front.center.service.rpc.product.impl;

import com.jd.gms.greatdane.domain.ClientInfo;
import com.jd.gms.greatdane.guideTemplate.domain.AfterSaleTemplateInfo;
import com.jd.gms.greatdane.guideTemplate.request.GetAfterSaleTemplateDetailParam;
import com.jd.gms.greatdane.guideTemplate.service.read.AfterSaleTemplateReadService;
import com.jd.gms.greatdane.response.GreatDaneResult;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.product.AfterSaleTemplateReadServiceRpc;
import com.jd.ump.profiler.CallerInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author houkaifan.1
 * @description: 模板id获取模版信息视频id
 * @date 2025/09/19 18:28
 */
@Slf4j
@Service
public class AfterSaleTemplateReadServiceRpcImpl implements AfterSaleTemplateReadServiceRpc {

    @Autowired
    private AfterSaleTemplateReadService afterSaleTemplateReadService;

    @Override
    public AfterSaleTemplateInfo getAfterSaleTemplateDetail(Long templateId) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.rpc.product.impl.AfterSaleTemplateReadServiceRpcImpl.getAfterSaleTemplateDetail");
        try {
            GetAfterSaleTemplateDetailParam request = new GetAfterSaleTemplateDetailParam();
            request.setTemplateId(templateId);
            ClientInfo clientInfo = new ClientInfo("", "newnethpfront", "", "", "");
            request.setClientInfo(clientInfo);
            log.info("AfterSaleTemplateReadServiceRpcImpl-->getAfterSaleTemplateDetail-->request:{}", JsonUtil.toJSONString(request));
            GreatDaneResult<AfterSaleTemplateInfo> afterSaleTemplateDetail = afterSaleTemplateReadService.getAfterSaleTemplateDetail(request);
            AfterSaleTemplateInfo result = afterSaleTemplateDetail.getResult();
            log.info("AfterSaleTemplateReadServiceRpcImpl-->getAfterSaleTemplateDetail-->result:{}", JsonUtil.toJSONString(result));
            if(Objects.isNull(result)){
                throw new RuntimeException("接口请求异常");
            }
            return result;
        } catch (Throwable t) {
            UmpUtil.getInstance().error(callerInfo);
            log.error("AfterSaleTemplateReadServiceRpcImpl -> getAfterSaleTemplateDetail, templateId:{}", JsonUtil.toJSONString(templateId), t);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }
}
