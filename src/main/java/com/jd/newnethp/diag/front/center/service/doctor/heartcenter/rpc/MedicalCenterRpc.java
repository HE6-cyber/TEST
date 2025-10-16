package com.jd.newnethp.diag.front.center.service.doctor.heartcenter.rpc;

import com.jd.cmp.soa.params.CmpArticleParam;
import com.jd.cmp.soa.vo.CmpArticleVO;
import com.jd.cmp.soa.vo.CmpJsfResult;
import com.jd.newnethp.diag.doctor.center.export.core.dto.JdVideoPlayInfoDTO;

import java.util.List;
import java.util.Map;

/**
 * 请填写类的描述
 *
 * @author makai5
 * @date 2019-12-09 23:22
 */
public interface MedicalCenterRpc {

    JdVideoPlayInfoDTO queryJdVideoPlayInfoByVid(Map<String,Object> paramMap);

    CmpJsfResult<List<CmpArticleVO>> queryArticlePageByParam(CmpArticleParam cmpArticleParam);

    CmpArticleVO queryArticleById(Integer articleId);

}
