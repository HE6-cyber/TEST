package com.jd.newnethp.diag.front.center.service.rpc.product;

import com.jd.lme.client.api.domain.read.response.LabelResult;

import java.util.Map;

public interface LmeLabelReadApiRpc {
    Map<String, LabelResult> listLabel(String skuId, String userPin);
}
