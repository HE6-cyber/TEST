package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 卡片详情信息
 */
@Data
public class ConfigCardDetail {
    /**
     * 卡片类型 1医生 2非医
     */
    private Integer cardType;
    /**
     * 标题
     */
    private String title;
    /**
     * 副标题
     */
    private String subTitle;

    /**
     * 副标题2
     */
    private String subTitle2;
    /**
     * 排序
     */
    private Integer sort;
    /**
     * 租户
     */
    private String tenantId;

    /**
     * sku价格
     */
    private BigDecimal price;
    /**
     * 初始价格
     */
    private BigDecimal initialPrice;

    /**
     * 权益总次数
     */
    private Integer totalCount;
    /**
     * 权益剩余次数
     */
    private Integer residueCount;
    /**
     * 权益Id
     */
    private Long beneficialId;
    /**
     * 权益provider
     */
    private Integer beneficialProvider;

    /**
     * 查询猜你想问
     */
    private Integer queryQuestion;


    /**
     * 拓展参数
     */
    private Map<String, Object> extParam;

    /**
     * 二合一时，卡片对应的图片地址
     * 问医生/问非医 对应的卡片头像
     */
    private String cardPictureUrl;

    /**
     * 按钮文案
     */
    private String buttonText;

    /**
     * 推荐医生模式 0:不展示推荐医生 1:覆盖该卡片，只展示推荐医生，2：在该卡片之后追加推荐医生卡片
     */
    private Integer recommendDoctorModel;

    /**
     * 推荐医生个数
     */
    private Integer recommendDoctorModelNum;

    /**
     * 查询猜你想问展示个数
     */
    private Integer queryQuestionNum;

    /**
     * 非全局的个性化的气泡文案（比如只在BD桶显示的 普通用户和新人用户的气泡展示）
     */
    private String bubbleIcon;
    /**
     * 按钮跳转链接
     */
    private String buttonJumpUrl;
    /**
     * 片背景图片
     */
    private String backGroundImgUrl;
    /**
     * 卡片背景颜色
     */
    private String backGroundColor;
    /**
     * 智能药师卡片标识
     */
    private Boolean boolAiPharmacist;
    /**
     * typeId: 0-非购后 1-购后智能药师 2-购后人工药师
     */
    private Integer typeId;
    /**
     * 按钮文案-划线文案
     */
    private String buttonStrikethroughText;
    /**
     * 预问诊场景值
     * 这个字段是plus2期临时加的，这个字段不要加值了，不然越来越乱，需要和前端一起梳理二合一的逻辑并进行重构
     */
    private Integer inquiryGuideSceneTemp;

}
