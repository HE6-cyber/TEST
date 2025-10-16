package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain;

import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;

import java.util.Objects;

/**
 * 配置枚举集合
 */
public interface AdviceConfigEnumCollection {

    /**
     * 配置类型
     */
    enum ConfigType{
        SKU(1,"sku类型配置"),
        SHOP(2,"店铺类型配置"),
        CATEGORY(3,"类目类型配置"),
        QUERY(4,"query词配置"),
        URL(5,"投放url配置"),
        JD_DOCTOR(6,"秒问京医"),
        JD_SEARCH(7,"问诊搜索直答"),
        BENEFICIAL_ID(8,"权益项id"),

        ;
        private Integer type;

        private String desc;

        ConfigType(Integer type, String desc) {
            this.type = type;
            this.desc = desc;
        }

        public Integer getType() {
            return type;
        }

        /**
         * 是否需要处理渠道
         * 只有configType为1、2、3 的时候需要比较渠道，其他的不需要处理
         * @return
         */
        public static Boolean isDealChannel(Integer code){
        if (SKU.getType().equals(code) || SHOP.getType().equals(code) || CATEGORY.getType().equals(code) || QUERY.getType().equals(code)){
                return true;
            }
            return Boolean.FALSE;
        }

        /**
         * 老的非医卡
         * 只有configType为1、2、3、4、5、8 的非医卡片是老卡片，下游放到introduceCardUrl 字段中
         * @return
         */
        public static Boolean isNonDoctorCard(Integer code){
            if (SKU.getType().equals(code) || SHOP.getType().equals(code)
                    || CATEGORY.getType().equals(code) || QUERY.getType().equals(code)
                    || URL.getType().equals(code) || BENEFICIAL_ID.getType().equals(code)){
                return true;
            }
            return Boolean.FALSE;
        }


    }

    /**
     * 配置位
     */
    enum ConfigLocationEnum{
        DOCTOR(1,"仅医生"),
        NO_DOCTOR(2,"非医"),
        TWO_IN_ONE(3,"二合一"),
        ;
        private Integer type;

        private String desc;

        ConfigLocationEnum(Integer type, String desc) {
            this.type = type;
            this.desc = desc;
        }

        public Integer getType() {
            return type;
        }
    }

    /**
     * 免费付费
     */
    enum PayTypeEnum{
        FREE(0,"免费"),
        PAY(1,"付费"),
        ;
        private Integer type;

        private String desc;

        PayTypeEnum(Integer type, String desc) {
            this.type = type;
            this.desc = desc;
        }

        public Integer getType() {
            return type;
        }
    }

    /**
     * 启用未启用
     */
    enum UseStatusEnum{
        NO_USE(0,"未启用"),
        USE(1,"启用"),
        EXPIRE(2,"已过期"),
        ;
        private Integer type;

        private String desc;

        UseStatusEnum(Integer type, String desc) {
            this.type = type;
            this.desc = desc;
        }

        public Integer getType() {
            return type;
        }
    }

    /**
     * 卡片类型
     *  卡片类型 1医生 2非医 3客服卡片  4咚咚转接 5 预问诊秒问京医和问诊搜索直达卡片
     */
    enum CardTypeEnum{
        DOCTOR(1,"医生卡片"),
        NO_DOCTOR(2,"非医卡片"),
        DONGDONG_KEFU_TRANSFER_PLUGIN(3,"咚咚转接插件"),
        DONGDONG_KEFU_TRANSFER_CARD(4,"咚咚转接卡片"),
        JD_DOCTOR_AND_SEARCH(5,"预问诊秒问京医和问诊搜索直达卡片"),
        DONGDONG_KEFU_TRANSFER_DOCTOR_PLUGIN(6,"咚咚医生转接插件"),
        DONGDONG_KEFU_TRANSFER_DOCTOR_CARD(7,"咚咚医生转接卡片"),
        GUIDE_CARD(8,"直接引导卡片"),
        GUIDE_AI_SUBMIT_CARD(9,"ai升级卡-对应实验4"),
        GUIDE_AI_PRE_CARD(10,"非医提单卡-对应实验3"),
        AI_ROLE_CARD(11,"ai角色卡"),
        ;
        private final Integer type;

        private final String desc;

        CardTypeEnum(Integer type, String desc) {
            this.type = type;
            this.desc = desc;
        }

        public Integer getType() {
            return type;
        }
    }

    enum ConfigChannelEnum {
        GOODSDETAIL(1,"商详问医生"),
        GOODSDETAIL_ASK(2,"商详问答"),
        GOODSDETAIL_DRUG_INSTRUCTIONS(3,"商详药品说明书"),
        DONGDONG(4,"咚咚客服转接"),
        SEARCH_CONTENT(5,"搜索内容"),
        SEARCH_JINGANG(6,"搜索金刚"),
        GOODSDETAIL_ONE_ASK_ONE_ANSWER(7,"商详一问一答"),
        DONGDONG_ASK_DOCTOR(8,"咚咚问医生"),
        MAIN_SEARCH_JISU(9,"主搜-极速问诊"),
        MAIN_SEARCH_ZHONGYI(10,"主搜-中医问诊"),
        MAIN_SEARCH_SKIN(11,"主搜-皮肤医院"),
        MAIN_SEARCH_PSYCHOLOGICAL(12,"主搜-心理专科"),
        RX_GOODSDETAIL(13,"处方药商详主治用法用量"),
        DRUG_ORDER_DETAIL(14,"药品订单详情页"),
        GOODSDETAIL_DRUG_OTC(15,"商详药品说明书一拖二OTC"),
        GOODSDETAIL_DRUG_RX(16,"商详药品说明书一拖二处方药"),
        AFTER_BUY(17,"买后必看"),
        GOODSDETAIL_DRUG_RX_VERSION_2(18,"商详药品说明书一拖二处方药激进版"),
        GOODSDETAIL_DRUG_COMMON(19,"商详通用说明书"),
        MEDICINE_ASK(20,"医药问答"),
        INSTANT_DELIVERY(21,"小时购说明书"),
        SMS_INSTANT_ARRIVE(22,"处方药商详主治用法用量-小时购"),
        GOODSDETAIL_ASK_AI(23,"商详问AI"),
        DIRECT_DOCTOR_ASK_GUESSASK(24,"定向医生猜你想问"),
        O2O_SEARCH_LIST(25,"O2O主搜列表"),
        O2O_SHOP_DETAIL(26,"O2O门详/垂搜"),
    ;


        /**
         * 渠道code
         */
        private  Integer code;
        /**
         * 渠道值
         */
        private String value;
        /**
         * 渠道描述
         */
        private String desc;


        ConfigChannelEnum(Integer code,String value){
            this.code = code;
            this.value = value;
        }

        public Integer getCode() {
            return code;
        }

        public void setCode(Integer code) {
            this.code = code;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }

        public String getDesc() {
            return desc;
        }

        public void setDesc(String desc) {
            this.desc = desc;
        }
    }


    default boolean checkConfig(PageDisplayContext pageDisplayContext){
        AdviceAssociateDTO adviceAssociateDTO = pageDisplayContext.find(PageDisplayConstant.CONTEXT_PARAM_ADVICE_CONFIG, AdviceAssociateDTO.class);
        if(Objects.nonNull(adviceAssociateDTO)){
            return false;
        }
        return ConfigLocationEnum.TWO_IN_ONE.type.equals(adviceAssociateDTO.getConfigLocation());
    }

}
