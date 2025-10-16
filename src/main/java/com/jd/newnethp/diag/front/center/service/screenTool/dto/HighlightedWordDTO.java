package com.jd.newnethp.diag.front.center.service.screenTool.dto;

/**
 * 高亮词对象
 */
public class HighlightedWordDTO {
    /**
     * 高亮词
     */
    private String highlightedWord;
    /**
     * 高亮词标签
     */
    private String highlightedWordTag;

    /**
     * 高亮词类型
     */
    private String type;
    /**
     * 替换策略
     */
    private String replaceMode;


    public String getHighlightedWord() {
        return highlightedWord;
    }

    public void setHighlightedWord(String highlightedWord) {
        this.highlightedWord = highlightedWord;
    }

    public String getHighlightedWordTag() {
        return highlightedWordTag;
    }

    public void setHighlightedWordTag(String highlightedWordTag) {
        this.highlightedWordTag = highlightedWordTag;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getReplaceMode() {
        return replaceMode;
    }

    public void setReplaceMode(String replaceMode) {
        this.replaceMode = replaceMode;
    }
}
