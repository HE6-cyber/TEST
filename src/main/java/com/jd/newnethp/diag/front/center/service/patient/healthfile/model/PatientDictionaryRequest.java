package com.jd.newnethp.diag.front.center.service.patient.healthfile.model;

import lombok.Data;

import java.util.Set;

@Data
public class PatientDictionaryRequest {
    //接口文档：https://cf.jd.com/pages/viewpage.action?pageId=279546355
    /**
     * 指定分配的值为1001
     * 分配给调用端的模板id
     */
    private Long templateId;
    /**
     * 查询标签类型集合
     */
    private Set<Integer> typeSet;
    /**
     * 字典id集合
     */
    private Set<Long> dictionaryIdSet;
    /**
     * 查询最深等级
     */
    private Integer maxLeave;
}
