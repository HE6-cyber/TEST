package com.jd.newnethp.diag.front.center.service.commonlist.constants;

import com.jd.medicine.b2c.base.export.error.ErrorCode;

/**
 * 列表 异常码
 *
 * @author chenweixu3
 * @date 2023/3/10 5:32 PM
 **/
public enum ListBusinessErrorCode implements ErrorCode {

    /**
     * 列表数据处理阻断式异常（将会阻断列表中当前遍历数据的处理，并从整体返回结果中删除该行数据）
     */
    LIST_DATA_PROCESS_BLOCKING_ERROR("230310001", "列表数据处理阻断式异常"),

    ;

    private final String code;
    private final String description;

    ListBusinessErrorCode(String code, String description) {
        this.code = code;
        this.description = description;
    }

    @Override
    public String getCode() {
        return this.code;
    }

    @Override
    public String getDescription() {
        return this.description;
    }

    @Override
    public String toString() {
        return String.format("Code:[%s], Description:[%s]. ", this.code, this.description);
    }

}