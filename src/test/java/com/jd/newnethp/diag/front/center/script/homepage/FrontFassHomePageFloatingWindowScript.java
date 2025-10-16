package com.jd.newnethp.diag.front.center.script.homepage;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.pagesupport.dto.PageSupportParamDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ReceiveNewUserRightDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.newuser.NewUserService;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportService;
import com.jd.newnethp.diag.front.center.service.patient.rights.RightsService;
import com.jd.newnethp.diag.front.center.service.patient.rights.param.ReceiveNewUserRightsParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 首页广告弹窗获取
 * @author lijingyi30
 * @date 2023-09-14 10:18
 */
public class FrontFassHomePageFloatingWindowScript extends SingletonScript {
    @Autowired
    private PageSupportService pageSupportService;
    @Autowired
    private RightsService rightsService;
    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private NewUserService newUserService;

    @Override
    public Object run(Binding binding) {
        Map<String,Object> resMap = new HashMap<>();
        logger.info("FrontFassHomePageFloatingWindowScript,run->binding={}", JsonUtil.toJSONString(binding));
        String pin = (String) binding.getVariable("pin");
        if(StringUtil.isNotBlank(pin)){
            // 首页新用户领券切量
            PageTouchstoneResult pageTouchstone = grayscaleService.pageTouchstone(pin, "JDHNethpPatient_75798", null, null);
            resMap.put("pageTouchstoneResult", pageTouchstone);
            if (Objects.nonNull(pageTouchstone) && Objects.equals("new1", pageTouchstone.getGrayscaleResultString())) {
                // 判断是否满足极速新人或者定向新人发券规则，满足则发对应的券并弹层
                Object sendCouponAndPopResult = newUserService.sendCouponAndPop(pin, "HomePageSendCouponAndPop", null);
                if (Objects.nonNull(sendCouponAndPopResult)) {
                    Map<String, Object> resultMap = (Map<String, Object>) sendCouponAndPopResult;
                    if (Objects.nonNull(resultMap.get("popUpFlag")) && (boolean) resultMap.get("popUpFlag")) {
                        logger.info("FrontFassHomePageFloatingWindowScript,run->resultMap={}", JsonUtil.toJSONString(resultMap));
                        return resultMap;
                    }
                }
            } else {
                ReceiveNewUserRightsParam receiveNewUserRightsParam = new ReceiveNewUserRightsParam();
                receiveNewUserRightsParam.setUserPin(pin);
                receiveNewUserRightsParam.setPageName("index");
                ReceiveNewUserRightDTO result = rightsService.homeReceiveNewUserCoupon(receiveNewUserRightsParam);
                if(Objects.nonNull(result)){
                    resMap.put("popUpFlag",result.isPopUpFlag());
                    if(Objects.nonNull(result.isPopUpFlag()) && result.isPopUpFlag()){
                        return resMap;
                    }
                }
            }
        }
        PageSupportParamDTO pageSupportParamDTO = new PageSupportParamDTO();
        pageSupportParamDTO.setPageId("home_page_pit_index_h5");
        Map object = (Map) pageSupportService.pageSupport(pageSupportParamDTO);
        logger.info("FrontFassHomePageFloatingWindowScript->run,object={}", JsonUtil.toJSONString(object));
        if(MapUtils.isEmpty(object)){
            return resMap;
        }
        List floatingWindowList = (List) object.get("floatingWindow");
        if(CollectionUtil.isEmpty(floatingWindowList)){
            return resMap;
        }
        Map map = (Map) floatingWindowList.get(0);
        resMap.put("floatingWindow",map);
        return resMap;
    }


}
