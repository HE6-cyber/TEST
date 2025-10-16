package com.jd.newnethp.diag.front.center.service.patient.ant.enums;


/**
 * @author wangmeng247
 * @date 2019/12/16 10:38:53
 */
public enum FacilitatorEnum {

    ANT_FACILITATOR_01(10160, "默认医生集团", "254e8b458f5a51f85dd4a2132b3cc163"),
    ANT_FACILITATOR_02(10161, "深圳地区", "82b2fbac54cf904f68b1f497929b086b"),
    ANT_FACILITATOR_03(10162, "肇庆地区医院", "2d10c284d0bc6757f33e2cf46e29e694"),
    ANT_FACILITATOR_04(10163, "顺德地区医院", "0baaef8ebfd0e985331e7cc886a7e1a1"),
    ANT_FACILITATOR_05(10164, "普宁市地区医院", "182756a5e8033ae9a2eea20a1ddfb997"),
    ANT_FACILITATOR_06(10165, "河南运营商", "46afc0b5bb614949aa1595f4305bbb60"),
    ANT_FACILITATOR_07(10166, "佛山地区医院", "5feeedb5325d7d6a0b6dda0f02fc10ba"),
    ANT_FACILITATOR_08(10167, "江门地区医院", "0cecb95238a46e5e7cb3aee3a9376cf4"),
    ANT_FACILITATOR_09(10168, "惠州市地区医院", "116cb6b3c13e59108e5e054cc6be1092"),
    ANT_FACILITATOR_10(10169, "韶关地区医院", "e915bce9b7e960a7a16c9e9df3d45646"),
    ANT_FACILITATOR_11(10170, "京东蚂蚁大夫医生集团", "f278c12b0799c08d5125585f55c23386"),
    ANT_FACILITATOR_12(10171, "清远地区医院", "d5801456f60e904d1ca39b33e1e527c3"),
    ANT_FACILITATOR_13(10172, "河源地区医院", "2de92cfe9c80ab6af8145b82d0c202a2"),
    ANT_FACILITATOR_14(10173, "祈福医院", "bb6a9b365bc7cbfb04ce284527733068"),
    ANT_FACILITATOR_15(10174, "佛山市顺德区妇幼保健院", "8b584aa49236c4dc10cb55ee2815bc4b"),
    ANT_FACILITATOR_16(10175, "汕头区域医院", "8c4c7c2eabdca5c594d88510748334bd"),
    ANT_FACILITATOR_17(10176, "湖北省黄石区域", "54bf3e334cbac286ff7de1c9433f4c92"),
    ANT_FACILITATOR_18(10177, "京东互联网医院", "2b721242666598406e84c7fe7db814f2"),
    ;
    private Integer facilitatorId;
    private String secret;
    private String desc;

    FacilitatorEnum(Integer facilitatorId, String desc, String secret){
        this.facilitatorId = facilitatorId;
        this.desc = desc;
        this.secret = secret;
    }

    public static FacilitatorEnum fromFacilitatorId(Integer facilitatorId) {
        if (null == facilitatorId) {
            return ANT_FACILITATOR_01;
        }
        for(FacilitatorEnum facilitatorEnum : FacilitatorEnum.values()) {
            if (facilitatorEnum.getFacilitatorId().equals(facilitatorId)) {
                return facilitatorEnum;
            }
        }
        return ANT_FACILITATOR_01;
    }

    public Integer getFacilitatorId() {
        return facilitatorId;
    }

    public FacilitatorEnum setFacilitatorId(Integer facilitatorId) {
        this.facilitatorId = facilitatorId;
        return this;
    }

    public String getSecret() {
        return secret;
    }

    public FacilitatorEnum setSecret(String secret) {
        this.secret = secret;
        return this;
    }

    public String getDesc() {
        return desc;
    }

    public FacilitatorEnum setDesc(String desc) {
        this.desc = desc;
        return this;
    }
}
