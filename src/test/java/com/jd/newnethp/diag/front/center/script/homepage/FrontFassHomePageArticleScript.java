package com.jd.newnethp.diag.front.center.script.homepage;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.cmp.soa.ugc.dto.ArticleDTO;
import com.jd.cmp.soa.ugc.dto.LabelDTO;
import com.jd.cmp.soa.ugc.dto.OriginalAuthorDTO;
import com.jd.cmp.soa.ugc.dto.UserWriterDTO;
import com.jd.cmp.soa.ugc.param.ArticleParam;
import com.jd.medicine.base.common.domain.request.JsfGwRequest;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.homepage.ArticleStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.homepage.HealthInformationChannelEnum;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.rpc.homepage.CmpArticleJsfServiceRPC;
import com.jd.newnethp.diag.front.center.service.rpc.homepage.CmpLabelServiceRPC;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.patient.center.export.core.dto.CmpArticleListDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.CmpLabelDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.homepage.article.CmpOriginalAuthorDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.homepage.article.CmpUserWriterDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.*;

/**
 * @author lijingyi30
 * @date 2023-09-14 10:18
 */
public class FrontFassHomePageArticleScript extends SingletonScript {
    @Autowired
    private CmpArticleJsfServiceRPC cmpArticleJsfServiceRPC;
    private Logger logger = LogUtil.getLogger(getClass());
    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassHomePageArticleScript,run->binding={}", JsonUtil.toJSONString(binding));
        if(!binding.hasVariable("labelIds") || !binding.hasVariable("page") || !binding.hasVariable("pageSize")){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            List<Integer> labelIdList = (List<Integer>) binding.getVariable("labelIds");
            if (CollectionUtils.isEmpty(labelIdList)) {
                throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
            }
            Integer page = (Integer) binding.getVariable("page");
            Integer pageSize = (Integer) binding.getVariable("pageSize");
            ArticleParam articleParam = new ArticleParam();
            articleParam.setPage(page);
            articleParam.setPageSize(pageSize);
            Set<Integer> articleStatus=new HashSet<>();
            articleStatus.add(ArticleStatusEnum.APPROVE.getStatus());
            //设置查询文章状态
            articleParam.setArticleStatus(articleStatus);
            articleParam.setChannelId(HealthInformationChannelEnum.INTERNET_HOSPITAL_HOMEPAGE.getChannelId());
            articleParam.setArticleLabelIds(new HashSet<Integer>(labelIdList));
            logger.info("FrontFassHomePageArticleScript->run，articleParam={}",JsonUtil.toJSONString(articleParam));
            List<ArticleDTO> articleList = cmpArticleJsfServiceRPC.queryArticles(articleParam);
            //把文章DTO中的标签ids转为 lableDTOList
            Map<String,Object> resMap = new HashMap<>();
            resMap.put("lableDTOList",convert2CmpArticleListDTO(articleList,labelIdList));
            return resMap;
        }catch (Exception e){
            logger.error("FrontFassHomePageArticleScript->run，业务异常",e);
            throw new BusinessException(BusinessErrorCode.UNKNOWN_ERROR);
        }
    }

    /**
     * 主换成CmpArticleListDTO对象
     *
     * @param articleList
     * @return
     */
    private List<CmpArticleListDTO> convert2CmpArticleListDTO(List<ArticleDTO> articleList, List<Integer> labelIdList) {
        logger.info("articleList value ={}",JSON.toJSONString(articleList));
        List<CmpArticleListDTO> result = new ArrayList<>();
        if (CollectionUtils.isEmpty(articleList)) {
            return result;
        }
        for (ArticleDTO articleDTO : articleList) {
            CmpArticleListDTO cmdArticleDTO = new CmpArticleListDTO();
            cmdArticleDTO.setArticleId(articleDTO.getId());
            cmdArticleDTO.setTitle(articleDTO.getTitle());
            cmdArticleDTO.setViceTitle(articleDTO.getViceTitle());
            cmdArticleDTO.setSummary(articleDTO.getSummary());
            cmdArticleDTO.setTitlePicUrl(articleDTO.getTitlePicUrl());
            //转换实体
            List<CmpLabelDTO> cmpLabelDTOS = convert2CmpLabelDTOList(articleDTO.getLabels());
            //设置排序
            sortLabelTag(cmpLabelDTOS, labelIdList);
            cmdArticleDTO.setLabelDTOList(cmpLabelDTOS);
            cmdArticleDTO.setBrowsecount(articleDTO.getBrowsecount());
            cmdArticleDTO.setFavoritecount(articleDTO.getFavoritecount());
            //转换成写手信息
            CmpUserWriterDTO userWriterDTO = convert2UserWriterDTO(articleDTO.getUserWriterDTO());
            cmdArticleDTO.setUserWriter(userWriterDTO);
            //原作者信息
            CmpOriginalAuthorDTO cmpOriginalAuthorDTO = convert2CmpOriginalAuthor(articleDTO.getOriginalAuthor());
            cmdArticleDTO.setOriginalAuthor(cmpOriginalAuthorDTO);
            result.add(cmdArticleDTO);
        }
        return result;
    }

    /**
     * 转换成CmpUserWriterDTO实体
     * @param userWriterDTO
     * @return
     */
    private CmpUserWriterDTO convert2UserWriterDTO(UserWriterDTO userWriterDTO){
        CmpUserWriterDTO userWriter=new CmpUserWriterDTO();
        if(userWriterDTO ==null){
            return userWriter;
        }
        userWriter.setNickName(userWriterDTO.getNickName());
        userWriter.setHeadPicUrl(userWriterDTO.getHeadPicUrl());
        userWriter.setChannelIds(userWriterDTO.getChannelIds());
        userWriter.setTenantUnid(userWriterDTO.getTenantUnid());
        userWriter.setTenantAppId(userWriterDTO.getTenantAppId());
        //为安全考虑将pin信息隐藏
//        userWriter.setUserPin(userWriterDTO.getUserPin());
        userWriter.setYn(userWriterDTO.getYn());
        return userWriter;
    }

    /**
     * 转换成CmpOriginalAuthor实体
     * @param authorDTO
     * @return
     */
    private CmpOriginalAuthorDTO convert2CmpOriginalAuthor(OriginalAuthorDTO authorDTO){
        CmpOriginalAuthorDTO cmpOriginalAuthorDTO=new CmpOriginalAuthorDTO();
        if(authorDTO == null){
            return cmpOriginalAuthorDTO;
        }
        cmpOriginalAuthorDTO.setArticleId(authorDTO.getArticleId());
        cmpOriginalAuthorDTO.setOriginalAuthorType(authorDTO.getOriginalAuthorType());
        //为安全考虑将pin信息隐藏
//        cmpOriginalAuthorDTO.setOriginalAuthorPin(authorDTO.getOriginalAuthorPin());
        cmpOriginalAuthorDTO.setOriginalAuthorId(authorDTO.getOriginalAuthorId());
        cmpOriginalAuthorDTO.setOriginalAuthorName(authorDTO.getOriginalAuthorName());
        cmpOriginalAuthorDTO.setOriginalAuthorTitle(authorDTO.getOriginalAuthorTitle());
        cmpOriginalAuthorDTO.setOriginalAuthorUnit(authorDTO.getOriginalAuthorUnit());
        cmpOriginalAuthorDTO.setOriginalAuthorDepart(authorDTO.getOriginalAuthorDepart());
        cmpOriginalAuthorDTO.setOriginalAuthorHeadPic(authorDTO.getOriginalAuthorHeadPic());
        return cmpOriginalAuthorDTO;
    }

    /**
     * 对标签排序
     *
     * @param labelDTOList
     */
    private void sortLabelTag(List<CmpLabelDTO> labelDTOList, List<Integer> labelIdList) {
        Map<Integer, Integer> labelIdsMap = arr2Map(labelIdList);
        int i = 0;
        for (CmpLabelDTO dto : labelDTOList) {
            Integer key=dto.getId();
            if (labelIdsMap.containsKey(key)) {
                dto.setSortNum(i + 1);
            }
            ++i;
        }
        Collections.sort(labelDTOList, new Comparator<CmpLabelDTO>() {
            @Override
            public int compare(CmpLabelDTO o1, CmpLabelDTO o2) {
                if(o1.getSortNum() == null ||  o2.getSortNum() == null) {
                    return 0;
                }else {
                    return o1.getSortNum().compareTo(o2.getSortNum());
                }
            }
        });
    }

    /**
     * 数组转换成map
     *
     * @param labelIdList
     * @return
     */
    private Map<Integer, Integer> arr2Map(List<Integer> labelIdList) {
        Map<Integer, Integer> map = new HashMap<>(labelIdList.size());
        for (Integer item : labelIdList) {
            map.put(item, item);
        }
        return map;
    }

    /**
     * 转换成CmpLabelDTO对象
     *
     * @param labelDTOList
     * @return
     */
    private List<CmpLabelDTO> convert2CmpLabelDTOList(List<LabelDTO> labelDTOList) {
        List<CmpLabelDTO> result = new ArrayList<>();
        if (CollectionUtils.isEmpty((List<LabelDTO>) labelDTOList)) {
            return result;
        }
        for (LabelDTO labelDTO : labelDTOList) {
            CmpLabelDTO cmpLabelDTO = new CmpLabelDTO();
            cmpLabelDTO.setId(labelDTO.getId());
            cmpLabelDTO.setLabelName(labelDTO.getName());
            result.add(cmpLabelDTO);
        }
        return result;
    }


}
