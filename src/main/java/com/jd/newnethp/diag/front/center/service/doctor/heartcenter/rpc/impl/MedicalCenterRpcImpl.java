package com.jd.newnethp.diag.front.center.service.doctor.heartcenter.rpc.impl;

import com.jd.cmp.soa.client.CmpArticleJsfService;
import com.jd.cmp.soa.params.CmpArticleParam;
import com.jd.cmp.soa.vo.CmpArticleVO;
import com.jd.cmp.soa.vo.CmpJsfResult;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.doctor.center.export.core.dto.JdVideoPlayInfoDTO;
import com.jd.newnethp.diag.export.doctor.service.JdVideoQueryExport;
import com.jd.newnethp.diag.front.center.service.doctor.heartcenter.rpc.MedicalCenterRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 请填写类的描述
 *
 * @author makai5
 * @date 2019-12-09 23:31
 */
@Service
public class MedicalCenterRpcImpl implements MedicalCenterRpc {

    /**
     * logger
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private JdVideoQueryExport jdVideoQueryExport;

    @Autowired
    private CmpArticleJsfService cmpArticleJsfService;

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.MedicalCenterRpcImpl.queryJdVideoPlayInfoByVid", mState = {JProEnum.TP, JProEnum.FunctionError})
    public JdVideoPlayInfoDTO queryJdVideoPlayInfoByVid(Map<String, Object> paramMap) {
        logger.info("MedicalCenterRpcImpl-->queryJdVideoPlayInfoByVid before rcp call| paramMap={}", paramMap);
        JdVideoPlayInfoDTO result = null;
        if (paramMap==null || paramMap.get("vid") == null) {
            return result;
        }
        if(paramMap.get("type") == null){
            paramMap.put("type","1");
        }
        if(paramMap.get("sharpness") == null){
            paramMap.put("sharpness","low");
        }
        Result<JdVideoPlayInfoDTO> jsfResult = jdVideoQueryExport.getJdVideoByVid(paramMap);
        logger.info("MedicalCenterRpcImpl-->queryJdVideoPlayInfoByVid after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
            result = jsfResult.getData();
        }
        return result;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.MedicalCenterRpcImpl.queryArticlePageByParam", mState = {JProEnum.TP, JProEnum.FunctionError})
    public CmpJsfResult<List<CmpArticleVO>> queryArticlePageByParam(CmpArticleParam cmpArticleParam) {
        logger.info("MedicalCenterRpcImpl-->queryArticlePageByParam before rcp call| cmpArticleParam={}", JsonUtil.toJSONString(cmpArticleParam));
        CmpJsfResult<List<CmpArticleVO>> result = null;
        if (cmpArticleParam==null || cmpArticleParam.getPage()==null || cmpArticleParam.getPageSize() == null) {
            return result;
        }
        CmpJsfResult<List<CmpArticleVO>> jsfResult = cmpArticleJsfService.queryByParam(cmpArticleParam);
        logger.info("MedicalCenterRpcImpl-->queryArticlePageByParam after rcp call| jsfResult={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && jsfResult.getSuccess() && jsfResult.getData() != null) {
            result = jsfResult;
        }
        return result;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.MedicalCenterRpcImpl.queryArticleById", mState = {JProEnum.TP, JProEnum.FunctionError})
    public CmpArticleVO queryArticleById(Integer articleId) {
        logger.info("MedicalCenterRpcImpl-->queryArticleById before rcp call| articleId={}", articleId);
        CmpArticleVO result = null;
        if (articleId==null) {
            return result;
        }
        CmpJsfResult<CmpArticleVO> jsfResult = cmpArticleJsfService.getArticleById(articleId);
        logger.info("MedicalCenterRpcImpl-->queryArticleById after rcp call| jsfResult={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && jsfResult.getSuccess() && jsfResult.getData() != null) {
            result = jsfResult.getData();
        }
        return result;
    }
}
