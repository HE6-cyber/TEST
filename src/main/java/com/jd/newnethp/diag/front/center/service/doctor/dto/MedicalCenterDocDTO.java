package com.jd.newnethp.diag.front.center.service.doctor.dto;

import com.jd.cmp.soa.vo.CmpArticleVO;
import com.jd.newnethp.diag.doctor.center.export.core.dto.JdVideoPlayInfoDTO;

/**
 * 医学中心文档对象
 *
 * @author makai5
 * @date 2019-12-09 18:39
 */
public class MedicalCenterDocDTO {

    /**
     * 文档类型 1.纯视频2.带视频的文章3.不带视频的文章
     */
    private Integer docType;

    /**
     * 视频信息
     */
    private JdVideoPlayInfoDTO jdVideoPlayInfoDTO;

    /**
     * 文章信息
     */
    private CmpArticleVO cmpArticleVO;


    public Integer getDocType() {
        return docType;
    }

    public void setDocType(Integer docType) {
        this.docType = docType;
    }

    public JdVideoPlayInfoDTO getJdVideoPlayInfoDTO() {
        return jdVideoPlayInfoDTO;
    }

    public void setJdVideoPlayInfoDTO(JdVideoPlayInfoDTO jdVideoPlayInfoDTO) {
        this.jdVideoPlayInfoDTO = jdVideoPlayInfoDTO;
    }

    public CmpArticleVO getCmpArticleVO() {
        return cmpArticleVO;
    }

    public void setCmpArticleVO(CmpArticleVO cmpArticleVO) {
        this.cmpArticleVO = cmpArticleVO;
    }
}
