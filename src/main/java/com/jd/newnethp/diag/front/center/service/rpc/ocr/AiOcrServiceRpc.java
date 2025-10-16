package com.jd.newnethp.diag.front.center.service.rpc.ocr;

/**
 * 处方/病历/检查资料的OCR识别
 *
 * @author zhaobaolin1
 * @date 2023-01-30 4:28 下午
 **/
public interface AiOcrServiceRpc {

    Boolean healthMaterialOcr(String url);
}
