package com.jd.newnethp.diag.front.center.service.patient.lrj.rpc;

import com.jd.newnethp.diag.patient.center.export.core.param.RelativeBindParam;

/**
 * 老人机 绑定rpc
 *
 * @author liudehui1
 * @date 2019-11-20 17:28
 */
public interface LrjBindRpc {
    /**
     * 获取 父母的pin
     *
     * @param childrenPin 子女pin
     * @param parentPhone 父母手机号
     * @return
     */
    String getParentPin(String childrenPin, String parentPhone);


    /**
     * 老人子女绑定
     *
     * @param relativeBindParam 绑定入参
     * @return Boolean
     */
    Boolean bind(RelativeBindParam relativeBindParam);

    /**
     * 老人子女解绑
     *
     * @param oldmanPin     老人pin
     * @param childrenPin 子女pin
     * @return Boolean
     */
    Boolean unbind(String oldmanPin, String childrenPin);


    /**
     * 查询子女pin绑定老人数量
     *
     * @param childrenPin 子女pin
     * @return 绑定数量
     */
    Integer countRelationByChildrenPin(String childrenPin);
}
