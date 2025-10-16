package com.jd.newnethp.diag.front.center.service.patient.lrj;

/**
 * 亲属绑定service
 *
 * @author madekai
 * @date 2019-11-20 20:52
 */
public interface LrjBindService {

    /**
     * 老人子女绑定
     *
     * @param oldManPhoneNo   老人手机号
     * @param childrenPhoneNo 子女手机号
     * @param childrenOpenId  子女openId
     * @return Boolean
     */
    Boolean bind(String oldManPhoneNo, String childrenPhoneNo, String childrenOpenId);

    /**
     * 老人子女解绑
     *
     * @param oldManPhoneNo   老人手机号
     * @param childrenPhoneNo 子女手机号
     * @param childrenOpenId  子女openId
     * @return Boolean
     */
    Boolean unbind(String oldManPhoneNo, String childrenPhoneNo, String childrenOpenId);


}
