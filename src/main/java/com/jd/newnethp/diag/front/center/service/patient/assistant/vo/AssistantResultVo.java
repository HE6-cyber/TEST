package com.jd.newnethp.diag.front.center.service.patient.assistant.vo;

import java.util.List;

/**
 * 请填写类的描述
 *
 * @author ext.yuanguolei
 * @date 2020-04-24 15:44
 */
public class AssistantResultVo {
    // 对话
    private String dialogue;

    // 是否选中
    private Boolean isSelected;

    /*
     * 若isSelected为true，必填
     * 建议id
     */
    private Long suggestId;

    // 建议选项id(04.16修改)
    // 患者点选了哪些选项
    private List<OptionVo> options;

    public String getDialogue() {
        return dialogue;
    }

    public void setDialogue(String dialogue) {
        this.dialogue = dialogue;
    }

    public Boolean getIsSelected() {
        return isSelected;
    }

    public void setIsSelected(Boolean selected) {
        isSelected = selected;
    }

    public Long getSuggestId() {
        return suggestId;
    }

    public void setSuggestId(Long suggestId) {
        this.suggestId = suggestId;
    }

    public List<OptionVo> getOptions() {
        return options;
    }

    public void setOptions(List<OptionVo> options) {
        this.options = options;
    }
}
