package com.jd.newnethp.diag.front.center.service.patient.limiting;

import lombok.AllArgsConstructor;

/**
 * @author yangqijie
 * @date 2022/1/18 2:58 下午
 **/
public interface TokenLimitingManager {

    /**
     * 申请token
     *
     * @param pin
     * @return
     */
    TokenResult applyToken(String pin);


    /**
     * 释放一个token
     */
    void releaseToken();


    @AllArgsConstructor
    class TokenResult {
        private String token;
        private long expirationTime;

        public String getToken() {
            return token;
        }

        public void setToken(String token) {
            this.token = token;
        }

        public long getExpirationTime() {
            return expirationTime;
        }

        public void setExpirationTime(long expirationTime) {
            this.expirationTime = expirationTime;
        }


    }
}
