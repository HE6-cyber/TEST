package com.jd.newnethp.diag.front.center.service.rpc.ocr.impl;

import com.jd.health.lab.contract.AIOcrService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.ocr.AiOcrServiceRpc;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.trade.basis.base.ResultBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * 处方/病历/检查资料的OCR识别
 * @author ：zhangna12
 * @date ：2022/7/11 4:23 下午
 */
@Service
public class AiOcrServiceRpcImpl implements AiOcrServiceRpc {
    private static final Logger log = LoggerFactory.getLogger(AiOcrServiceRpcImpl.class);

    /**
     * 处方/病历/检查资料的OCR识别
     */
    @Resource
    private AIOcrService aiOcrService;

    /**
     * OCR识别接口，正常返回
     */
    private static Integer AI_RESULT_CODE_SUCCESS = 0;

    /**
     * OCR识别接口，算法解析失败
     */
    private static Integer AI_RESULT_CODE_FAIL = 1;

    /**
     * OCR识别接口，接口超时
     */
    private static Integer AI_RESULT_CODE_TIMEOUT = 2;

    /**
     * 判断处方/病历/检查资料的OCR接口
     *
     * 异常默认校验通过
     * https://cf.jd.com/pages/viewpage.action?pageId=904804896
     * @param url 图片url
     * @return 校验结果
     */
    @Override
    public Boolean healthMaterialOcr(String url) {
        log.info("AiOcrServiceRpcImpl -> healthMaterialOcr start, url={}", url);
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.AI_OCR_SERVICE_HEALTH_MATERIAL_OCR);
        try{
            Map param = new HashMap();
            param.put("imageUrl",url);
            ResultBuilder<Map<String, Object>> jsfResult = aiOcrService.healthMaterialOcr(param);
            log.info("AiOcrServiceRpcImpl -> healthMaterialOcr end, jsfResult={}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult == null){
                return false;
            }
            // 校验不通过，接口超时，为校验不通过。校验通过，接口异常默认通过。
            if (AI_RESULT_CODE_SUCCESS.equals(jsfResult.getCode())){
                Map<String, Object> resultData = jsfResult.getData();
                if (resultData.get("yn") != null && Boolean.valueOf((Boolean)resultData.get("yn"))){
                    return true;
                }
            }
        } catch(Throwable e){
            log.error("AiOcrServiceRpcImpl -> healthMaterialOcr error.", e);
            UmpUtil.getInstance().error(callerInfo);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return false;
    }
}
