package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain;

public interface SurveyEnumCollection {

    enum ButtonName{
        FILL_IN_NOW("FillInNow","立即填写"),
        VIEW_NOW("ViewNow","立即查看"),
        I_GOT_IT("IGotIt","我知道了"),
        RECEIVE_REWARD("ReceiveReward","领取奖励"),
        DONE("Done","已完成"),
        STOP("Stop","已结束"),
        GO_VIEW("GoView","去查看"),
        UPLOAD("Upload","去上传"),
        CLOCK_IN("ClockIn","去打卡"),
        BINDING("Binding","去绑定"),
        ASK_DOCTOR("askDoctor","问医生"),

        ;

        private String key;

        private String desc;

        ButtonName(String key, String desc) {
            this.key = key;
            this.desc = desc;
        }

        public String getKey() {
            return key;
        }
    }
    /**
     * 前端交互类型
     */
    enum OperationType{
        REQUEST(1,"请求"),
        REQUEST_JUMP(2,"请求并跳转"),
        REQUEST_POPUP(3,"请求并弹窗"),
        JUMP(4,"只跳转"),
        TOAST(5,"toast提示"),
        NOTHING(6,"只展示"),
        POPUP_REQUEST(7,"弹窗并请求")  //使用于提醒时
        ;
        private Integer type;

        private String desc;

        OperationType(Integer type, String desc) {
            this.type = type;
            this.desc = desc;
        }

        public Integer getType() {
            return type;
        }
    }
    /**
     * 有无奖励领取
     */
    enum HaveReward{
        HAVE(1,"有奖励"),
        NO(0,"无奖励")
        ;
        private Integer status;

        private String desc;

        HaveReward(Integer status, String desc) {
            this.status = status;
            this.desc = desc;
        }

        public Integer getStatus() {
            return status;
        }
    }

    /**
     * 随访类型
     */
    enum TaskItemType{
        SCALE(1, "量表"),
        INQUIRY_TABLE(2, "问诊表"),
        EDUCATION_ARTICLE(3, "患教文章"),
        ALERT(4, "提醒"),
        CRF(6,"CRF表"),
        ;
        private final Integer type;

        private final String desc;

        TaskItemType(Integer type, String desc) {
            this.type = type;
            this.desc = desc;
        }

        public Integer getType() {
            return type;
        }

        public String getDesc() {
            return desc;
        }
    }

    /**
     * 随访系统的奖励领取状态
     */
    enum ReceiveStatus{
        SUCCESS(1,"领取成功"),
        FAIL(2,"领取失败"),
        RISK_CONTROL(3,"风控失败"),
        ;
        private Integer status;

        private String desc;

        ReceiveStatus(Integer status, String desc) {
            this.status = status;
            this.desc = desc;
        }

        public Integer getStatus() {
            return status;
        }

        public String getDesc() {
            return desc;
        }
    }

    /**
     * 奖励领取状态--前台自定义
     */
    enum ReceiveRewardStatus{
        NOT_RECEIVE(0,"未领取"),
        SUCCESS(1,"领取成功"),
        FAIL(2,"领取失败")
        ;
        private Integer status;

        private String desc;

        ReceiveRewardStatus(Integer status, String desc) {
            this.status = status;
            this.desc = desc;
        }

        public Integer getStatus() {
            return status;
        }

        public String getDesc() {
            return desc;
        }
    }
    /**
     * 随访状态
     */
    enum TaskStatus{
        WAIT_ACCEPT(0,"待接受"),
        TODO(1,"未开始"),
        DOING(2,"进行中"),
        DONE(3,"已完成"),
        STOP(4,"已停止"),
        WAIT_START(5, "待开启");
        private Integer status;

        private String desc;

        TaskStatus(Integer status, String desc) {
            this.status = status;
            this.desc = desc;
        }

        public Integer getStatus() {
            return status;
        }

        public String getDesc() {
            return desc;
        }
    }

    /**
     * 随访列表前端展示状态
     */
    enum TaskShowStatus{
        DOING(1,"进行中"),
        END_SERVICE_DUE(2,"已结束-服务到期"),
        END_HAND_STOP(3,"已结束-手动终止"),

        WAIT_START(4,"待开启");
        private Integer status;

        private String desc;

        TaskShowStatus(Integer status, String desc) {
            this.status = status;
            this.desc = desc;
        }

        public Integer getStatus() {
            return status;
        }

        public String getDesc() {
            return desc;
        }
    }


    /**
     * 随访计划结束状态
     * 1未开始手动结束 2未完成手动结束 3未完成自动结束
     */
    enum TaskStopStatus{
        NOT_BEGIN_HAND_STOP(1,"未开始手动结束"),
        NOT_FINISH_HAND_STOP(2,"未完成手动结束"),
        NOT_FINISH_AUTO_STOP(3,"未完成自动结束");
        private Integer status;

        private String desc;

        TaskStopStatus(Integer status, String desc) {
            this.status = status;
            this.desc = desc;
        }

        public  static Boolean isHandStop(Integer code){
            if (TaskStopStatus.NOT_BEGIN_HAND_STOP.status.equals(code) || TaskStopStatus.NOT_FINISH_HAND_STOP.status.equals(code)){
                return true;
            }
            return  false;
        }

        public Integer getStatus() {
            return status;
        }

        public String getDesc() {
            return desc;
        }
    }

    enum  FreeType{
        FREE(1,"免费"),
        NOT_FREE(2,"付费");
        private Integer status;

        private String desc;

        FreeType(Integer status, String desc) {
            this.status = status;
            this.desc = desc;
        }

        public Integer getStatus() {
            return status;
        }

        public String getDesc() {
            return desc;
        }
    }
}
