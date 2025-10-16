package com.jd.newnethp.diag.front.center.service.screenTool.impl;

import com.jd.newnethp.diag.front.center.export.dto.ScreenBaseInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.screen.dto.ScreenItemInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.screen.dto.ScreenItemInfoParam;
import com.jd.newnethp.diag.front.center.export.patient.screen.dto.ScreenRecordInfoParam;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenToolInfoClientService;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * @ClassName ScreenToolInfoClientServiceImpl
 * @Author gaoyanguo3
 * @Description
 * @Date 15:47 2025/6/5
 **/

@Service
@Slf4j
public class ScreenToolInfoClientServiceImpl implements ScreenToolInfoClientService {



    @Autowired
    private VegaService vegaService;



    @Override
    public ScreenItemInfoDTO createOrUpdateScreenItemInfo(ScreenItemInfoParam param) {
        Map<String,Object>   faasMap = new HashMap<>();
        faasMap.put("param",param);
        ScreenItemInfoDTO screenItemInfoDTO = (ScreenItemInfoDTO) vegaService.executeScript("ChatbotCreateOrUpdateScreenItemInfoVega",faasMap);
        return screenItemInfoDTO;
    }

    @Override
    public ScreenBaseInfoDTO createScreenRecordInfo(ScreenRecordInfoParam param) {
        Map<String,Object>   faasMap = new HashMap<>();
        faasMap.put("param",param);
        ScreenBaseInfoDTO screenBaseInfoDTO = (ScreenBaseInfoDTO) vegaService.executeScript("ChatbotCreateScreenRecordInfoVega",faasMap);
        return screenBaseInfoDTO;
    }
}
