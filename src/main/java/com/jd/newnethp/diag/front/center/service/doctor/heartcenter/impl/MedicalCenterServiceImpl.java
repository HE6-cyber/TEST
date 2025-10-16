package com.jd.newnethp.diag.front.center.service.doctor.heartcenter.impl;

import com.jd.cmp.soa.params.CmpArticleParam;
import com.jd.cmp.soa.vo.CmpArticleVO;
import com.jd.cmp.soa.vo.CmpJsfResult;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.doctor.center.export.core.dto.JdVideoPlayInfoDTO;
import com.jd.newnethp.diag.front.center.common.enums.MedicalCenterDocTypeEnum;
import com.jd.newnethp.diag.front.center.service.doctor.dto.MedicalCenterDocDTO;
import com.jd.newnethp.diag.front.center.service.doctor.heartcenter.MedicalCenterService;
import com.jd.newnethp.diag.front.center.service.doctor.heartcenter.rpc.MedicalCenterRpc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 请填写类的描述
 *
 * @author makai5
 * @date 2019-12-09 21:03
 */
@Service
public class MedicalCenterServiceImpl implements MedicalCenterService {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private MedicalCenterRpc medicalCenterRpc;

    @Override
    public Pagination<MedicalCenterDocDTO> queryDocumentPageByParam(CmpArticleParam cmpArticleParam, Map<String, Object> videoParam) {
        Pagination<MedicalCenterDocDTO> pagination = null;
        CmpJsfResult<List<CmpArticleVO>> cmpJsfResult =  medicalCenterRpc.queryArticlePageByParam(cmpArticleParam);
        if(cmpJsfResult==null || cmpJsfResult.getPage()==null || CollectionUtil.isEmpty(cmpJsfResult.getData())){
            return pagination;
        }
        pagination = new Pagination<>();
        List<MedicalCenterDocDTO> list = new ArrayList<>();
        pagination.setTotalCount((int) cmpJsfResult.getPage().getTotalCount());
        pagination.setPageSize(cmpJsfResult.getPage().getPageSize());
        pagination.setPageNo(cmpJsfResult.getPage().getCurrentPage());
        pagination.setData(list);
        List<CmpArticleVO> cmpArticleVOS = cmpJsfResult.getData();
        for(CmpArticleVO cmpArticleVO : cmpArticleVOS){
            try{
                if(StringUtil.isBlank(cmpArticleVO.getLabelIds())){
                    continue;
                }
                MedicalCenterDocDTO medicalCenterDocDTO = new MedicalCenterDocDTO();
                String[] labelIds = cmpArticleVO.getLabelIds().split(",");
                for(String labelId : labelIds){
                    if(StringUtil.isBlank(labelId)){
                        continue;
                    }
                    if(MedicalCenterDocTypeEnum.VIDEO.getArticleLabelId().equals(labelId)){
                        medicalCenterDocDTO.setDocType(MedicalCenterDocTypeEnum.VIDEO.getId());
                        break;
                    }else if(MedicalCenterDocTypeEnum.ARTICLE_WITH_VIDEO.getArticleLabelId().equals(labelId)){
                        medicalCenterDocDTO.setDocType(MedicalCenterDocTypeEnum.ARTICLE_WITH_VIDEO.getId());
                        break;
                    }else if(MedicalCenterDocTypeEnum.ARTICLE_NO_VIDEO.getArticleLabelId().equals(labelId)){
                        medicalCenterDocDTO.setDocType(MedicalCenterDocTypeEnum.ARTICLE_NO_VIDEO.getId());
                        break;
                    }else{
                        medicalCenterDocDTO.setDocType(MedicalCenterDocTypeEnum.OTHER.getId());
                    }
                }
                if(MedicalCenterDocTypeEnum.OTHER.getId().equals(medicalCenterDocDTO.getDocType())){
                    continue;
                }
                medicalCenterDocDTO.setCmpArticleVO(cmpArticleVO);
                list.add(medicalCenterDocDTO);
                if(StringUtil.isNotBlank(cmpArticleVO.getSummary()) &&
                        (MedicalCenterDocTypeEnum.ARTICLE_WITH_VIDEO.getId().equals(medicalCenterDocDTO.getDocType()) ||
                                MedicalCenterDocTypeEnum.VIDEO.getId().equals(medicalCenterDocDTO.getDocType()) )){

                    Long vid = Long.valueOf(StringUtil.trim(cmpArticleVO.getSummary()));
                    if(videoParam==null){
                        videoParam = new HashMap<>();
                    }
                    videoParam.put("vid",vid);
                    JdVideoPlayInfoDTO jdVideoPlayInfoDTO = medicalCenterRpc.queryJdVideoPlayInfoByVid(videoParam);
                    if(jdVideoPlayInfoDTO!=null){
                        medicalCenterDocDTO.setJdVideoPlayInfoDTO(jdVideoPlayInfoDTO);
                        cmpArticleVO.setSummary("");
                    }
                }
            } catch (Exception e) {
                logger.error("MedicalCenterServiceImpl -> queryDocumentPageByParam query jdvideo error,e={}",e);
                continue;
            }
        }
        return pagination;
    }

    @Override
    public MedicalCenterDocDTO queryDocumentDetailById(Integer articleId, Map<String, Object> videoParam) {
        if(articleId == null){
            return null;
        }
        CmpArticleVO cmpArticleVO = medicalCenterRpc.queryArticleById(articleId);
        if(cmpArticleVO == null){
            return null;
        }
        MedicalCenterDocDTO medicalCenterDocDTO = new MedicalCenterDocDTO();
        medicalCenterDocDTO.setDocType(MedicalCenterDocTypeEnum.ARTICLE_NO_VIDEO.getId());
        medicalCenterDocDTO.setCmpArticleVO(cmpArticleVO);
        if(StringUtil.isNotBlank(cmpArticleVO.getSummary())){
            try {
                Long vid = Long.valueOf(StringUtil.trim(cmpArticleVO.getSummary()));
                if(videoParam==null){
                    videoParam = new HashMap<>();
                }
                videoParam.put("vid",vid);
                JdVideoPlayInfoDTO jdVideoPlayInfoDTO = medicalCenterRpc.queryJdVideoPlayInfoByVid(videoParam);
                if(jdVideoPlayInfoDTO!=null){
                    if(StringUtil.isBlank(cmpArticleVO.getContent())){
                        medicalCenterDocDTO.setDocType(MedicalCenterDocTypeEnum.VIDEO.getId());
                    }else{
                        medicalCenterDocDTO.setDocType(MedicalCenterDocTypeEnum.ARTICLE_WITH_VIDEO.getId());
                    }
                    medicalCenterDocDTO.setJdVideoPlayInfoDTO(jdVideoPlayInfoDTO);
                    cmpArticleVO.setSummary(null);
                }
            } catch (Exception e) {
                logger.error("MedicalCenterServiceImpl -> queryDocumentDetailById query jdvideo error,e={}",e);
            }
        }
        return medicalCenterDocDTO;
    }
}
