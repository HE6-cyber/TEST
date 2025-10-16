package com.jd.newnethp.diag.front.center.service.out.impl;

import com.jd.health.ares.open.platform.export.dto.AccountBindingResultDTO;
import com.jd.health.ares.open.platform.export.dto.BindUserInfoParamDTO;
import com.jd.health.ares.open.platform.export.service.through.RmrbProjectExportService;
import com.jd.healthy.rpc.provider.context.JsfResult;
import com.jd.healthy.rpc.provider.dto.AccountBindingDTO;
import com.jd.healthy.rpc.provider.service.AccountBindingJsfService;
import com.jd.healthy.rpc.provider.vo.AccountBindingVO;
import com.jd.medicine.base.common.domain.request.JsfGwRequest;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.out.PeopleNewsService;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 请填写类的描述
 *
 * @author zhengkai5
 * @date 2019-12-18 10:53
 */
@Service
public class PeopleNewsServiceImpl implements PeopleNewsService {
    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private AccountBindingJsfService accountBindingJsfService;

    @Autowired
    private RmrbProjectExportService rmrbProjectExportService;
    @Autowired
    private GrayscaleService grayscaleService;

    /**
     * 人民日报用户pin和accessToken绑定 (不关心返回结果)
     * @param gwMap
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-patient-center-rpc-AccountBindingJsfService.saveUserPinOnAccessToken", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void saveUserPinOnAccessToken(Map gwMap) {
        try {
            JsfGwRequest jsfGwRequest = new JsfGwRequest(gwMap);
            String tenantType=JsonUtil.parseObject(jsfGwRequest.getBody()).getString("tenantType");
            if(!TenantTypeEnum.JD_RMRB.getCode().equals(tenantType)){
                return;
            }
            String userPin = jsfGwRequest.getPin();
            String accessToken = getCookieValueByName(jsfGwRequest.getCookie(),"dailyAccessToken",false);
            logger.info("人民日报用户pin和accessToken绑定,userPin={},accessToken={}",userPin,accessToken);
            if(StringUtil.isBlank(userPin) || StringUtil.isBlank(accessToken)){
                return;
            }
            if (grayscaleService.simpleGrayscale(GrayscaleConstants.RMRB_SAVEUSERPINONACCESSTOKEN_SWITCH, userPin, false)){
                BindUserInfoParamDTO dto = new BindUserInfoParamDTO();
                dto.setAppId("622929f1d6f44ff799d4d7de4d959987");
                dto.setUserPin(userPin);
                dto.setAccessToken(accessToken);
                com.jd.health.ares.open.platform.domain.common.JsfResult<AccountBindingResultDTO> resultNew = rmrbProjectExportService.saveUserPinOnAccessToken(dto);
                logger.info("人民日报用户pin和accessToken绑定,userPin={},resultNew={}",userPin, JsonUtil.toJSONString(resultNew));
            }else {
                AccountBindingDTO param=new AccountBindingDTO();
                param.setUserPin(userPin);
                param.setAccessToken(accessToken);
                JsfResult<AccountBindingVO> result= accountBindingJsfService.saveUserPinOnAccessToken(param);
                logger.info("人民日报用户pin和accessToken绑定,userPin={},result={}",userPin, JsonUtil.toJSONString(result));
            }

        }catch (Throwable throwable){
            logger.error("人民日报用户pin和accessToken绑定失败！",throwable);
        }
    }

    /**
     * getCookieValueByName
     */
    private String getCookieValueByName(String cookie, String cookieKey, boolean isMacOs) {

        String startKey = cookieKey + "=";

        String[] cookieArrays = cookie.split(";");
        for (String cookieItem : cookieArrays) {
            cookieItem = cookieItem.trim();
            if (cookieItem.startsWith(startKey)) {
                //提取value
                String substring = cookieItem.substring(startKey.length()).trim();
                //去除最后一个 = 号
                int lastIndexOf = substring.lastIndexOf("=");
                if (isMacOs && lastIndexOf != -1) {
                    substring = substring.substring(0, lastIndexOf).trim();
                }
                return substring;
            }
        }
        return "";
    }
}
