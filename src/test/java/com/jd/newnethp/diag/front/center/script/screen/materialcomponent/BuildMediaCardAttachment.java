package com.jd.newnethp.diag.front.center.script.screen.materialcomponent;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.gms.crs.model.VideoCollect;
import com.jd.gms.greatdane.guideTemplate.domain.AfterSaleTemplateInfo;
import com.jd.gms.greatdane.guideTemplate.domain.AfterSaleTemplatePart;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.dto.product.SkuInfoDTO;
import com.jd.newnethp.diag.common.exchange.rpc.ProductQueryRpc;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.product.AfterSaleTemplateReadServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.product.VODServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.product.impl.AssemblyRpcServiceImpl;
import com.jd.newnethp.diag.front.center.service.rpc.product.param.VideoMarkResultDTO;
import com.jd.newnethp.diag.front.center.service.rpc.screen.KnowledgeBaseInfoClientRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.BusinessAttachment;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.knowledge.base.client.shanheai.dto.KnowledgeSkuImageInfoDTO;
import com.jdh.knowledge.base.client.shanheai.param.KnowledgeBaseQueryParam;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

class BuildMediaCardAttachment extends SingletonScript {

    public static final String NHD_PRODUCT_DETAIL = "ndpf_product_detail_skuid01_";

    @Resource
    private DuccUtil duccUtil;

    @Resource
    private  KnowledgeBaseInfoClientRpc knowledgeBaseInfoClientRpc;

    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private BrowseHistoryApiRpc browseHistoryApiRpc;
    @Autowired
    private AssemblyRpcServiceImpl assemblyRpcServiceImpl;
    @Autowired
    private VODServiceRpc vodServiceRpc;
    @Autowired
    private ProductQueryRpc productQueryRpc;
    @Autowired
    private AfterSaleTemplateReadServiceRpc afterSaleTemplateReadServiceRpc;

    private static final Map<String, String> INTENT_MEDIA_MAP = new HashMap<>();
    static {
        // 合理用药信息分类映射表
        INTENT_MEDIA_MAP.put("合理用药-用法用量", "使用方法");
        INTENT_MEDIA_MAP.put("合理用药-用法用量-剂量频次", "使用方法");
        INTENT_MEDIA_MAP.put("合理用药-用法用量-疗程", "使用方法");
        INTENT_MEDIA_MAP.put("合理用药-用法用量-给药时机", "使用方法");
        INTENT_MEDIA_MAP.put("合理用药-用法用量-给药方法", "使用方法");
        INTENT_MEDIA_MAP.put("合理用药-用法用量-儿童用药", "使用方法");
        INTENT_MEDIA_MAP.put("合理用药-适应症", "适用范围");
        INTENT_MEDIA_MAP.put("合理用药-适应症-疾病", "适用范围");
        INTENT_MEDIA_MAP.put("合理用药-适应症-功效/原理/药理作用", "适用范围");
        INTENT_MEDIA_MAP.put("合理用药-适应症-起效时间/维持时间", "适用范围");
        INTENT_MEDIA_MAP.put("合理用药-适用人群", "适用范围");
        INTENT_MEDIA_MAP.put("合理用药-特殊人群", "适用范围");
        INTENT_MEDIA_MAP.put("合理用药-特殊人群-肝肾功能不全者用药", "适用范围");
        INTENT_MEDIA_MAP.put("合理用药-特殊人群-儿童患者用药", "适用范围");
        INTENT_MEDIA_MAP.put("合理用药-特殊人群-老年患者用药", "适用范围");
        INTENT_MEDIA_MAP.put("合理用药-特殊人群-孕哺用药", "适用范围");
        INTENT_MEDIA_MAP.put("合理用药-特殊人群-过敏人群用药", "适用范围");
        INTENT_MEDIA_MAP.put("合理用药-特殊人群-蚕豆病", "适用范围");
        INTENT_MEDIA_MAP.put("合理用药-特殊人群-其他", "适用范围");
        INTENT_MEDIA_MAP.put("合理用药-用药禁忌", "注意事项");
        INTENT_MEDIA_MAP.put("合理用药-药物相互作用", "注意事项");
        INTENT_MEDIA_MAP.put("合理用药-注意事项", "注意事项");
        INTENT_MEDIA_MAP.put("合理用药-长期用药安全性", "注意事项");
        INTENT_MEDIA_MAP.put("合理用药-不良反应", "注意事项");
        INTENT_MEDIA_MAP.put("合理用药-其他药品信息-成分", "成分/组成");
        INTENT_MEDIA_MAP.put("合理用药-有效性", "原理");

    }

    private static final List<String> videoList = new ArrayList<>();
    static {
        videoList.add("合理用药-用法用量");
        videoList.add("合理用药-用法用量-剂量频次");
        videoList.add("合理用药-用法用量-疗程");
        videoList.add("合理用药-用法用量-给药时机");
        videoList.add("合理用药-用法用量-给药方法");
        videoList.add("合理用药-用法用量-儿童用药");
    }


    @Override
    public Object run(Binding binding) {
        logger.info("BuildMediaCardAttachment -> run | binding:{}", JSON.toJSONString(binding));
        Object param = binding.getVariable("screenItemInfo");
        if (Objects.isNull(param)) {
            logger.error("BuildMediaCardAttachment screenItemInfo is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) param;

        BusinessAttachment businessAttachment = (BusinessAttachment) binding.getVariable("businessAttachment");
        if (businessAttachment == null) {
            logger.error("BuildMediaCardAttachment businessAttachment is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        //根据skuid查询图片视频信息
        String subcommand = businessAttachment.getSubcommand();
        if (StringUtils.isBlank(subcommand)) {
            String content = businessAttachment.getContent();
            if(StringUtils.isNotBlank(content)){
                List<JSONObject> jsonObjects = JsonUtil.parseArray(content, JSONObject.class);
                if(CollectionUtil.isNotEmpty(jsonObjects)){
                    subcommand = jsonObjects.get(0).getString("subcommand");
                }
            }
        }
        logger.info("BuildMediaCardAttachment->run,subcommand:{}", subcommand);

        //获取skuid信息
        String skuId = ScreenRecordUtil.getStringValueFromExtInfo(screenItemInfo.getRecordExtInfo(), "drugskuId");
        //String skuId = "100051573082";
        if (skuId == null) {
            logger.info("BuildMediaCardAttachment->run,未获取到skuId");
            return null;
        }
        logger.info("BuildMediaCardAttachment->run,skuId:{}", skuId);

        //如果不在map里不处理
        if (!INTENT_MEDIA_MAP.containsKey(subcommand)) {
            logger.info("BuildMediaCardAttachment->run,subcommand:{}不在map里不处理", subcommand);
            return null;
        }
        //构建视频图片卡片
        JSONObject mediaJsonList = getMediaJsonList(subcommand, skuId);
        logger.info("BuildMediaCardAttachment->run,根据当前的skuid构造的卡片信息为:{}", JsonUtil.toJSONString(mediaJsonList));
        //若skuid无法匹配，根据同品id分别取图片和视频，若存在多个，默认取排序首个的同品内skudid。
        if(Objects.isNull(mediaJsonList)){
            KnowledgeBaseQueryParam groupQueryParam = new KnowledgeBaseQueryParam();
            groupQueryParam.setScene("nourishment");
            groupQueryParam.setSkuId(Long.valueOf(skuId));
            List<String> skuIds = knowledgeBaseInfoClientRpc.searchSameGroupSkuIds(groupQueryParam);
            if(CollectionUtil.isNotEmpty(skuIds)){
                //过滤非本skuid及去重sukid返回skuid列表取前三个
                skuIds = skuIds.stream().filter(e->!e.equals(skuId)).distinct().limit(3).collect(Collectors.toList());
                logger.info("BuildMediaCardAttachment->run,根据同品id查到的同类三个skuid列表为:{}", JsonUtil.toJSONString(skuIds));
                if(CollectionUtil.isNotEmpty(skuIds)){
                    for(String skuIdStr:skuIds){
                        JSONObject mediaJsonListOther = getMediaJsonList(subcommand, skuIdStr);
                        if(Objects.nonNull(mediaJsonListOther)){
                            return mediaJsonListOther;
                        }
                    }
                }
            }
        }

        return mediaJsonList;
    }


    /**
     * 根据skuid获取图片视频信息
     * @param subcommand
     * @param skuId
     * @return
     */
    private JSONObject getMediaJsonList(String subcommand, String skuId) {
        List<KnowledgeSkuImageInfoDTO> imageInfoList = new ArrayList<>();

        //根据对应map获取意图对应的图片或者视频类型
        String pictureType = INTENT_MEDIA_MAP.get(subcommand);
        //视频类型固定为操作演示视频
        String videoType = "操作视频";
        List<JSONObject> mediaContentList = new ArrayList<>();
        String title = "";
        //优先按照skuid进行图片和视频匹配,查询图片信息
        KnowledgeBaseQueryParam queryParam = new KnowledgeBaseQueryParam();
        queryParam.setSkuId(Long.valueOf(skuId));
        //queryParam.setSkuId(100051573082L);
        List<KnowledgeSkuImageInfoDTO> imageInfoListDB = knowledgeBaseInfoClientRpc.querySkuImageInfoBySkuId(queryParam);
        //取KnowledgeSkuImageInfoDTO中的imageLabels,样例["使用方法","适用范围"],取第一个和当前subcommand对应的值进行匹配过滤
        if(CollectionUtil.isNotEmpty(imageInfoListDB)){
            for (KnowledgeSkuImageInfoDTO imageInfo : imageInfoListDB) {
                String[] imageLabels = imageInfo.getImageLabels().split(",");
                for (String imageLabel : imageLabels) {
                    if (imageLabel.contains(pictureType)) {
                        imageInfoList.add(imageInfo);
                    }
                }
            }
        }
        logger.info("BuildMediaCardAttachment->run,根据skuid查询的图片信息为:{}", JsonUtil.toJSONString(imageInfoList));
        //如果查到的图片数量大于2,截取前两个
        if (CollectionUtil.isNotEmpty(imageInfoList)) {
            title = "相关图片";
            //imageInfoList列表只保留imageUrl相同的一条数据
            Set<String> imageUrlSet = new HashSet<>();
            for (KnowledgeSkuImageInfoDTO imageInfo : imageInfoList) {
                imageUrlSet.add(imageInfo.getImageUrl());
            }
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("text", pictureType);
            jsonObject.put("imageUrl", imageUrlSet);
            jsonObject.put("type", "image");
            mediaContentList.add(jsonObject);
        }

        //根据视频意图map查询视频内容信息
        if(videoList.contains(subcommand)){
            //查询视频信息
            JSONObject videoContentObj = duccUtil.getObjectConfig(DuccResource.SCREENTOOL_CONFIG, "media_sku_map_1", JSONObject.class, new JSONObject());
            if (!videoContentObj.containsKey(skuId)) {
                videoContentObj = duccUtil.getObjectConfig(DuccResource.SCREENTOOL_CONFIG, "media_sku_map_2", JSONObject.class, new JSONObject());
            }
            if(!videoContentObj.containsKey(skuId)){
                videoContentObj = duccUtil.getObjectConfig(DuccResource.SCREENTOOL_CONFIG, "media_sku_map_3", JSONObject.class, new JSONObject());
            }
            if(!videoContentObj.containsKey(skuId)){
                videoContentObj = duccUtil.getObjectConfig(DuccResource.SCREENTOOL_CONFIG, "media_sku_map_4", JSONObject.class, new JSONObject());
            }
            logger.info("BuildMediaCardAttachment->run,是否包含当前skuid:{}", videoContentObj.containsKey(skuId));

            String videoContentId = "";
            String videoImageUrl = "";
            String linkUrl = "";

            if (videoContentObj.containsKey(skuId)) {
                videoContentId = videoContentObj.getString(skuId);
                if (StringUtils.isNotBlank(videoContentId)) {
                    //如果没有图片且有视频,显示相关视频
                    if (CollectionUtil.isEmpty(imageInfoList)) {
                        title = "相关视频";
                    }
                    videoImageUrl = getProductImageUrl(skuId);
                    linkUrl = "https://cont.healthjd.com/content/" + videoContentId;
                }
            } else{
                final SkuInfoDTO skuInfoDTO = productQueryRpc.querySkuInfo(skuId);
                if (Objects.nonNull(skuInfoDTO)) {
                    String vid = null;
                    if (StringUtils.isNotBlank(skuInfoDTO.getJbeq())) {
                        vid = findVidFromAfterSaleTemplate(skuInfoDTO.getJbeq());
                    } else {
                        String cid = String.valueOf(skuInfoDTO.getCid());
                        JSONObject videoObj = duccUtil.getObjectConfig(DuccResource.SCREENTOOL_CONFIG_NEW, "video_cid_map_168", JSONObject.class, new JSONObject());
                        if (videoObj.containsKey(cid) && Objects.equals(videoObj.get(cid), 1)) {
                            List<VideoCollect> videoCollects = getVideoCollectsBySkuId(skuId);
                            vid = findVidFromVideoCollects(videoCollects);
                        }
                    }

                    if (StringUtils.isNotBlank(vid)) {
                        VideoMarkResultDTO videoMarkResultDTO = vodServiceRpc.getVideoPlayInfoByTraffic(Long.parseLong(vid));
                        if (StringUtils.isNotBlank(videoMarkResultDTO.getPlayUrl())) {
                            title = "相关视频";
                            linkUrl = videoMarkResultDTO.getPlayUrl();
                            videoImageUrl = getProductImageUrl(skuId);
                        }
                    }

                }


            }
            // 判空处理：只有 linkUrl 不为空才添加到 mediaContentList
            if (StringUtils.isNotBlank(linkUrl)) {
                JSONObject videoJsonObj = new JSONObject();
                videoJsonObj.put("linkUrl", linkUrl);
                videoJsonObj.put("imageUrl", Collections.singletonList(videoImageUrl));
                videoJsonObj.put("text", videoType);
                videoJsonObj.put("type", "video");
                mediaContentList.add(videoJsonObj);
            }
        }

        //有图片视频数据返回,否则返回null
        if(CollectionUtil.isNotEmpty(mediaContentList)){
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("title", title);
            jsonObject.put("productid", skuId);
            jsonObject.put("list",mediaContentList);
            logger.info("BuildMediaCardAttachment->getMediaJsonList,skuId:{},生成的消息为:{}", skuId, JsonUtil.toJSONString(jsonObject));
            return jsonObject;
        }
        logger.info("BuildMediaCardAttachment->getMediaJsonList,skuId:{},无图片视频数据", skuId);
        return null;
    }

    /**
     * 获取商品主图URL
     */
    private String getProductImageUrl(String skuId) {
        String productStr = jimRedisService.get(NHD_PRODUCT_DETAIL + skuId);
        if (StringUtil.isNotBlank(productStr)) {
            ProductInfo productInfo = JsonUtil.parseObject(productStr, ProductInfo.class);
            if (productInfo != null) {
                return productInfo.getImgDfsUrl();
            }
        }
        Map<String, ProductInfo> productInfoMap = browseHistoryApiRpc.getProductInfoBySkuId(Collections.singletonList(skuId));
        logger.info("BuildMediaCardAttachment.getProductInfoBySkuId 查询咨询品相关数据，查询商品数据结果：{}", JsonUtil.toJSONString(productInfoMap));
        if (Objects.nonNull(productInfoMap) && !productInfoMap.isEmpty()) {
            ProductInfo productInfo = productInfoMap.get(skuId);
            if (Objects.nonNull(productInfo)) {
                return productInfo.getImgDfsUrl();
            }
        }
        return null;
    }

    private String findVidFromAfterSaleTemplate(String jbeq) {
        AfterSaleTemplateInfo detail = afterSaleTemplateReadServiceRpc.getAfterSaleTemplateDetail(Long.valueOf(jbeq));
        Map<Integer, List<AfterSaleTemplatePart>> partsMap = detail.getAfterSaleTemplateParts();
        if (MapUtils.isEmpty(partsMap)) return null;

        for (List<AfterSaleTemplatePart> partList : partsMap.values()) {
            if (CollectionUtils.isEmpty(partList)) continue;
            for (AfterSaleTemplatePart part : partList) {
                if (part != null && part.getContentType() == 0 && StringUtils.isNotBlank(part.getContent())) {
                    return part.getContent();
                }
            }
        }
        return null;
    }

    private List<VideoCollect> getVideoCollectsBySkuId(String skuId) {
        Set<String> skuIdSet = Collections.singleton(skuId);
        Map<String, List<VideoCollect>> videoMap = assemblyRpcServiceImpl.queryVideos(skuIdSet);
        return videoMap.getOrDefault(skuId, Collections.emptyList());
    }

    private String findVidFromVideoCollects(List<VideoCollect> videoCollects) {
        if (CollectionUtil.isEmpty(videoCollects)) return null;
        for (VideoCollect videoCollect : videoCollects) {
            if ("1".equals(videoCollect.getVideoType())) {
                return videoCollect.getVideoId();
            }
        }
        return null;
    }

}
