package com.jd.newnethp.diag.front.center.service.patient.iconbubble.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.IconBubbleStyleEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.pagesupport.dto.PageSupportParamDTO;
import com.jd.newnethp.diag.front.center.common.utils.JSLTUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportService;
import com.jd.newnethp.diag.front.center.service.patient.iconbubble.IconBubbleRuleService;
import com.jd.newnethp.diag.front.center.service.patient.iconbubble.IconBubbleService;
import com.jd.newnethp.diag.front.center.service.patient.iconbubble.domain.DiagnoseBubble;
import com.jd.newnethp.diag.front.center.service.patient.iconbubble.domain.IconBubbleInfo;
import com.jd.newnethp.diag.front.center.service.patient.iconbubble.domain.PitIconBubble;
import com.jd.newnethp.diag.front.center.service.patient.user.UserInfoService;
import com.jd.newnethp.diag.front.center.service.patient.user.initData.vo.UserTagVO;
import com.jd.newnethp.diag.front.center.service.rpc.review.MarketingBubblePictureExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.MarketingBubblePictureDTO;
import com.jd.newnethp.diag.review.center.export.dto.MarketingBubblePictureParamDTO;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.*;
import java.util.stream.Collectors;


/**
 * @author zhuping32
 * @version 1.0.0
 * @Description 图标气泡业务
 * @createTime 2022年05月11日 15:00:00
 */
@Service
public class IconBubbleServiceImpl implements IconBubbleService {

    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private Map<String, IconBubbleRuleService> iconBubbleRuleServiceMap;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private UserInfoService userInfoService;

    @Autowired
    private PageSupportService pageSupportService;

    @Autowired
    private MarketingBubblePictureExportRpc marketingBubblePictureExportRpc;


    @Override
    public List<PitIconBubble> getHomePagePitIconBubble(String userPin, String tenantType, String channel, String page) {
        Boolean bubbleSwitch = duccUtil.getBooleanConfig(DuccResource.GENERIC_SYSTEM, DuccConstant.GET_DIAGNOSE_BUBBLE_SWITCH, true);
        if(bubbleSwitch){
            return getHomePagePitIconBubbleByPageSupport(userPin, channel, page);
        }
        String iconBubbleConfig;
        if(StringUtil.isNotBlank(channel) && StringUtil.isNotBlank(page)){
            iconBubbleConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.HOMEPAGE_ICON_BUBBLE_CONFIG + "_" +channel + "_" + page, "[]");
        } else {
            iconBubbleConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.HOMEPAGE_ICON_BUBBLE_CONFIG, "[]");
        }

        List<PitIconBubble> pitIconBubbles = JSONObject.parseArray(iconBubbleConfig, PitIconBubble.class);
        if(CollectionUtils.isEmpty(pitIconBubbles)) {
            return pitIconBubbles;
        }

        logger.info("replaceBubbleInfo-pitIconBubbles={} iconBubbleRuleServiceMap={}", JsonUtil.toJSONString(pitIconBubbles), JsonUtil.toJSONString(iconBubbleRuleServiceMap));

        replaceBubbleInfo(pitIconBubbles, userPin, tenantType);

        return pitIconBubbles;
    }

    /**
     *
     * @param userPin
     * @param channel
     * @param page
     * @return
     */
    private List<PitIconBubble> getHomePagePitIconBubbleByPageSupport(String userPin, String channel, String page){
        String pageId = StringUtil.isNotBlank(channel) && StringUtil.isNotBlank(page) ? "home_page_pit_index_wxMini" : "home_page_pit_index_h5";
        PageSupportParamDTO pageSupportParamDTO = new PageSupportParamDTO();
        pageSupportParamDTO.setPageId(pageId);
        pageSupportParamDTO.setPin(userPin);
        Object pageSupport = pageSupportService.pageSupport(pageSupportParamDTO);
        if(Objects.nonNull(pageSupport)){
            JSONObject json = JsonUtil.parseObject(JsonUtil.toJSONString(pageSupport));
            JSONArray bubble = json.getJSONArray("bubble");
            //bubble.stream().collect(Collectors.groupingBy(JSONObject :: getLong("pitId"));
            List<IconBubbleInfo> pitIconBubbleList = new ArrayList<>();
            for (Object obj : bubble) {
                JSONObject bubleJson =  JsonUtil.parseObject(JsonUtil.toJSONString(obj));
                IconBubbleInfo iconBubbleInfo = new IconBubbleInfo();
                iconBubbleInfo.setPitId(bubleJson.getInteger("pitId"));
                iconBubbleInfo.setId(bubleJson.getLong("materialId"));
                iconBubbleInfo.setBubble(bubleJson.getString("bubble"));
                Integer styleType = bubleJson.getInteger("styleType");
                if(styleType != null && styleType == 1){
                    iconBubbleInfo.setStyleType(IconBubbleStyleEnum.PLUS.getType());
                } else if(styleType != null && styleType == 0){
                    iconBubbleInfo.setStyleType(IconBubbleStyleEnum.USUAL.getType());
                }
                iconBubbleInfo.setIconUrl(bubleJson.getString("iconUrl"));
                pitIconBubbleList.add(iconBubbleInfo);
            }
            Map<Integer, List<IconBubbleInfo>> pitMap = pitIconBubbleList.stream().collect(Collectors.groupingBy(IconBubbleInfo::getPitId));
            List<PitIconBubble> pitIconBubbles = new ArrayList<>();
            pitMap.forEach((key, value)->{
                PitIconBubble pitIconBubble = new PitIconBubble();
                pitIconBubble.setPitId(key);
                pitIconBubble.setIcons(value);
                pitIconBubbles.add(pitIconBubble);
            });
            return pitIconBubbles;
        }
        return null;
    }

    /**
     * 如果配置了bubbleRuleService则替换汽泡信息
     * @param pitIconBubbles
     */
    private void replaceBubbleInfo(List<PitIconBubble> pitIconBubbles, String userPin, String tenantType) {
        pitIconBubbles.forEach(i->{
            List<IconBubbleInfo> icons = i.getIcons();
            if(CollectionUtils.isNotEmpty(icons)) {
                icons.forEach(j->{
                    if(StringUtil.isNotBlank(j.getBubbleRuleService())) {
                        IconBubbleRuleService iconBubbleRuleService = iconBubbleRuleServiceMap.get(j.getBubbleRuleService());
                        if(iconBubbleRuleService != null) {
                            // 执行替换逻辑
                            iconBubbleRuleService.replaceBubbleInfo(j, userPin, tenantType);
                        }
                    }
                });
            }
        });
    }

    /**
     * 查询问诊气泡
     * @param userPin
     * @return
     */
    @Override
    public DiagnoseBubble getDiagnoseBubble(String userPin, String pageId) {
        Boolean bubblePictiureLogicSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "bubble_picture_logic_switch", true);
        DiagnoseBubble result = new DiagnoseBubble();
        result.setBubbleType(0);
        result.setTipImg("");
        List<UserTagVO> userTagVOList = userInfoService.userTag(userPin, pageId);
        if(CollectionUtil.isNotEmpty(userTagVOList)){
            Map map = new HashMap();
            map.put("userTagVOList", userTagVOList);
            String jslt = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.GET_DIAGNOSE_BUBBLE_JSLT + pageId, "");
            String tagType = JSLTUtil.jsonAdapt(jslt, jslt, JsonUtil.toJSONString(map));
            logger.info("IconBubbleServiceImpl->getDiagnoseBubble,jslt={},tagType={},userTagVOList={}", jslt, tagType, JsonUtil.toJSONString(userTagVOList));
            UserTagVO userTagVO = userTagVOList.stream().filter(item -> item.getTagType().toString().equals(tagType)).findFirst().orElseThrow(null);
            result.setBubbleType(userTagVO.getTagType());
            if (!bubblePictiureLogicSwitch) {
                result.setTipImg(userTagVO.getIconUrl());
            }
        }
        if (bubblePictiureLogicSwitch) {
            // 获取标签类型和人群mapping关系
            Map<String, Integer> tagTypeCrowdMapping = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, DuccConstant.TAG_TYPE_CROWD_MAPPING_CONFIG, Map.class, null);
            if (Objects.nonNull(result.getBubbleType()) && MapUtils.isNotEmpty(tagTypeCrowdMapping) && Objects.nonNull(tagTypeCrowdMapping.get(result.getBubbleType().toString()))) {
                MarketingBubblePictureParamDTO param = new MarketingBubblePictureParamDTO();
                param.setCrowd(tagTypeCrowdMapping.get(result.getBubbleType().toString()));
                logger.info("IconBubbleServiceImpl->getDiagnoseBubble->userPin={}, crowd={}", userPin, param.getCrowd());
                MarketingBubblePictureDTO marketingBubblePicture = marketingBubblePictureExportRpc.getMarketingBubblePictureInfo(param);
                if (Objects.nonNull(marketingBubblePicture)) {
                    result.setTipImg(marketingBubblePicture.getBubblePicture());
                }
            } else {
                logger.error("IconBubbleServiceImpl->getDiagnoseBubble->未发现该标签类型对应的人群，bubbleType={}", result.getBubbleType());
            }
        }
        return result;
    }

}
