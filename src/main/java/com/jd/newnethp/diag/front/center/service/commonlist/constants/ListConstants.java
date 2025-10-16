package com.jd.newnethp.diag.front.center.service.commonlist.constants;

/**
 * 列表 常量
 *
 * @author chenweixu3
 * @date 2023/3/10 5:51 PM
 **/
public class ListConstants {

    /**
     * 问诊单列表-默认虚拟医生头像链接
     */
    public final static String DIAG_LIST_DEFAULT_VIRTUAL_DOCTOR_HEAD_PORTRAIT = "jfs/t1/67294/10/3760/7638/5d1f0b3eE1c2cbea5/4402f33c0eb91d32.png";

    /**
     * 问诊单列表-默认医生头像链接
     */
    public static final String DIAG_LIST_DEFAULT_DOCTOR_HEAD_PORTRAIT = "jfs/t6517/62/2232097483/6302/3183b4f3/595f4a50Ndcc9f483.png";

    /**
     * 问诊单列表-默认‘医生分配中’的文案
     */
    public static final String DIAG_LIST_DEAULT_VIRTUAL_DOCTOR_ALLOCATION_CONTENT = "医生分配中...";

    /**
     * 问诊单列表-京东医生助手
     */
    public static final String DIAG_LIST_JD_DOCTOR_HELPER = "京东医生助手";

    /**
     * 问诊单列表-电话问诊用户取消超时-1h
     */
    public final static Long DIAG_LIST_PHONE_USER_CANCEL_TIMEOUT = 60 * 60 * 1000L;

    /**
     * 问诊单列表-极速电话问诊用户五分钟后显示取消按钮
     */
    public static final Long DIAG_LIST_QUICK_PHONE_USER_CANCEL = 5 * 60 * 1000L;

    /**
     * 问诊单列表-非定向单支付后超过15分钟用户取消
     */
    public static final Long DIAG_LIST_NOT_DIRECTIONAL_DIAG_TIMEOUT = 15 * 60 * 1000L;

    /**
     * 医生状态  1: 正常，0: 被注销
     */
    public final static Integer DIAG_LIST_DOCTOR_CANCEL_STATUS = 0;

    /**
     * 分诊进度,1-未分出医生,2-分出医生
     */
    public final static Integer TRIAGESCHEDULE_1 = 1;

    /**
     * 分诊进度,1-未分出医生,2-分出医生
     */
    public final static Integer TRIAGESCHEDULE_2 = 2;

    /**
     * 逗号分隔符
     */
    public final static String SEPARATOR_COMMA = ",";

    /**
     * 问诊单列表-容量最小值
     */
    public final static Integer DIAG_LIST_PAGE_SIZE_MIN = 1;

    /**
     * 问诊单列表-容量最大值
     */
    public final static Integer DIAG_LIST_PAGE_SIZE_MAX = 30;

    /**
     * 问诊单列表-key
     */
    public final static String DIAG_LIST_VIDEO_FAST_KEY = "diagTypeList";

}