package com.jd.newnethp.diag.front.center.service.commonlist.constants;

/**
 * 列表 redis key常量
 *
 * @author chenweixu3
 * @date 2023/3/10 6:21 PM
 **/
public class ListRedisConstants {

    /**
     * 问诊单列表-医生头像缓存key
     */
    public final static String DIAG_LIST_DOCTOR_HEAD_PORTRAIT_CACHE_KEY = "front_diag_order_list_doctor_head_portrait_";

    /**
     * 问诊单列表-医生职业缓存key
     */
    public final static String DIAG_LIST_DOCTOR_PROFESSION_PORTRAIT_CACHE_KEY = "front_diag_order_list_doctor_profession_portrait_";

    /**
     * 问诊单列表-医生头像缓存时间,单位分钟
     */
    public final static long DIAG_LIST_DOCTOR_HEAD_PORTRAIT_CACHE_TIMEOUT = 2;

}