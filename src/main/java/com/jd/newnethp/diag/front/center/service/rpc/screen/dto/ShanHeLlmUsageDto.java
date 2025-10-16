package com.jd.newnethp.diag.front.center.service.rpc.screen.dto;

public class ShanHeLlmUsageDto {
    private Integer total_tokens;

    private Integer completion_tokens;

    private String prompt_tokens;

    public Integer getTotal_tokens() {
        return total_tokens;
    }

    public void setTotal_tokens(Integer total_tokens) {
        this.total_tokens = total_tokens;
    }

    public Integer getCompletion_tokens() {
        return completion_tokens;
    }

    public void setCompletion_tokens(Integer completion_tokens) {
        this.completion_tokens = completion_tokens;
    }

    public String getPrompt_tokens() {
        return prompt_tokens;
    }

    public void setPrompt_tokens(String prompt_tokens) {
        this.prompt_tokens = prompt_tokens;
    }
}
