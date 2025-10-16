package com.jd.newnethp.diag.front.center.service.doctor.heartcenter;

import com.jd.cmp.soa.params.CmpArticleParam;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.newnethp.diag.front.center.service.doctor.dto.MedicalCenterDocDTO;

import java.util.Map;

/**
 * 请填写类的描述
 *
 * @author makai5
 * @date 2019-12-09 18:11
 */
public interface MedicalCenterService {


    Pagination<MedicalCenterDocDTO> queryDocumentPageByParam(CmpArticleParam cmpArticleParam, Map<String,Object> videoParam);


    MedicalCenterDocDTO queryDocumentDetailById(Integer articleId, Map<String,Object> videoParam);
}
