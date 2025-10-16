package com.jd.newnethp.diag.front.center.service.patient.assistant.vo;

/**
 * 问题建议选项
 *
 * @author ext.yuanguolei
 * @date 2020-04-24 15:31
 */
public class OptionVo {
    // 选项ID
    private Long optionId;

    // 选项内容
    private String option;

    //自由输入内容
    private String optionInput;

    public Long getOptionId() {
        return optionId;
    }

    public void setOptionId(Long optionId) {
        this.optionId = optionId;
    }

    public String getOption() {
        return option;
    }

    public void setOption(String option) {
        this.option = option;
    }

    public String getOptionInput() {
        return optionInput;
    }

    public void setOptionInput(String optionInput) {
        this.optionInput = optionInput;
    }
}
