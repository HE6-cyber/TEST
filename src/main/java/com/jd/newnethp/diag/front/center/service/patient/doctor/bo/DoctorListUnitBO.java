package com.jd.newnethp.diag.front.center.service.patient.doctor.bo;

import lombok.Data;

import java.util.List;

/**
 * 请填写类的描述
 *
 * @author liujiangshan1
 * @date 2022-06-30 14:06
 */
@Data
public class DoctorListUnitBO {




    @Data
    public static class DoctorListTagBO{
        /**
         * 一级标签
         */
        private List<TagBO> firstTags;
        /**
         * 二级标签
         */
        private List<TagBO> secondTags;

        /**
         * 不去查本地医生的医院hopitailId;
         */
        private List<String> exclueHospital;
    }

    @Data
    public static class HomeDoctorListTagBO{
        /**
         * 是否启用
         */
        private Boolean enable;

        /**
         * 是否启用 在线
         */
        private Boolean online=true;

        /**
         * 是否启用本地
         */
        private Boolean inlocal=true;
        /**
         * 在线标签
         */
        private TagBO onlienTag;

        /**
         * 本地标签
         */
        private TagBO localTag;

        /**
         * 不去查本地医生的医院hopitailId;
         */
        private List<String> exclueHospital;
    }

    /**
     * 展示的标签
     */
    @Data
    public static class TagBO{
        /**
         * 标签字段
         */
        private String tagField;

        /**
         * 标签类型
         */
        private Integer tagType;

        /**
         * 标签名称（用于展示）
         */
        private String tagContent;

        /**
         * 标签跳转url
         */
        private String tagUrl;

        /**
         * 标签背景url
         */
        private String tagBackgroundUrl;

        /**
         * 标签排序
         */
        private Integer tagSort;
    }
}
