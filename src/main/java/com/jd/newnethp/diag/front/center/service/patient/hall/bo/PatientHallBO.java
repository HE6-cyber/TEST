package com.jd.newnethp.diag.front.center.service.patient.hall.bo;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

import java.util.List;

/**
 * 门诊大厅BO
 *
 * @author wuhongguang1
 * @version 1.0
 * @date 2022/4/13 8:18 下午
 */
@Data
public class PatientHallBO {

    /**
     * 科室排序BO
     */
    @Data
    public static class SortBO {

        /**
         * 科室id
         */
        private Long departmentId;

        /**
         * 科室名称
         */
        private String departmentName;

        /**
         * 排序
         */
        private Integer sortNo;

        /**
         * 优先排序
         */
        private Integer firstSortNo;

        /**
         * 配置性别
         */
        private Integer gender;
    }

    /**
     * 医生服务BO
     */
    @Data
    public static class ServiceBO {

        /**
         * 主数据服务唯一码：serviceType+businessType+sceneCode
         */
        private String uniqueCode;

        /**
         * 场景值
         */
        private Integer businessScene;

        /**
         * 服务名称
         */
        private String serviceName;

        /**
         * 服务简称
         */
        private String serviceShortName;

        /**
         * 服务描述
         */
        private String serviceDesc;

        /**
         * 服务场景时间
         */
        private String serviceSceneTime;
    }

    /**
     * 门诊大厅标签BO--医生列表
     */
    @Data
    public static class LabelBO {

        /**
         * 医生在线状态,HallOnlineStatusEnum
         */
        private Integer onlineStatus;

        /**
         * 门诊大厅标签
         */
        private String hallLabel;

        /**
         * 门诊大厅描述
         */
        private String hallDesc;
    }

    /**
     * 预问诊科室BO
     */
    @Data
    public static class PreDiagBO {
        /**
         * 跳转地址
         */
        private String url;
        /**
         * 排序列表
         */
        private List<SortBO> sortList;

    }

    /**
     * 卡片VO
     */
    @Data
    public static class CardBO {
        /**
         * 标题
         */
        private String title;
        /**
         * 二级标题
         */
        private String subTitle;

        /**
         * 因为某些数据要高亮
         */
        private List<String> subTitleList;

        /**
         * 二级标题获取规则
         */
        private String subTitleRule;

        /**
         * 业务idlist
         */
        public List<String> businessId;


        /**
         * 业务idlist
         */
        public List<String> labelList;

        /**
         * 业务idlist
         */
        public List<String> featureList;

        /**
         * 描述
         */
        private String desc;
        /**
         * 卡片url
         */
        private String cardUrl;
        /**
         * 卡片地址
         */
        private String cardImg;

        /**
         * 规则参数
         */
        private JSONObject param;

    }

    /**
     * 医生服务BO
     */
    @Data
    public static class TextDoctorConfigBO {

        /**
         * 查询count
         */
        private Integer queryCount;

        /**
         *  图文结束前 30分钟 停止展示
         */
        private Integer showEndMinute;
        /**
         * 并发度 上限
         */
        private Integer concurrencyUpper;

        /**
         * 展示的服务list
         */
        private List<ServiceBO> showList;

        /**
         * 执行的组件模块
         */
        private List<String> moduleList;

    }
}
