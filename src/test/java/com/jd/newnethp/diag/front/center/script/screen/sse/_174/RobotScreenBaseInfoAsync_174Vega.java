package com.jd.newnethp.diag.front.center.script.screen.sse._174;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.rpc.screen.JdhChatLlmService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.JdhChatLlmBaseReqDto;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.JdhChatLlmMessageDto;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.diag.review.center.export.dto.HistoryMsgSummaryDocument;
import com.jd.newnethp.diag.review.center.export.dto.HistoryMsgSummaryQueryParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class RobotScreenBaseInfoAsync_174Vega extends SingletonScript {

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;
    @Autowired
    private JdhChatLlmService jdhChatLlmService;
    @Autowired
    private DuccUtil duccUtil;
    @Resource
    private JimRedisService jimRedisService;

    @Override
    public Object run(Binding binding) {
        logger.info("RobotScreenBaseInfoAsync_174Vega.run binding={}", JsonUtil.toJSONString(binding));
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
        boolean addMessage = false;
        if (screenItemInfo.getExtInfo().containsKey("isNewRecord")) {
            if ((boolean) screenItemInfo.getExtInfo().get("isNewRecord")) {
                addMessage = true;
            }
        }
        if (!addMessage) {
            logger.info("RobotScreenBaseInfoAsync_174Vega.run first message has added");
            return null;
        }
        String deleteLockKey = RobotRedisKeyUtil.getRecordDeleteLockKey(screenItemInfo.getScreenItemId(), screenItemInfo.getPin());
        boolean deleteFlag = jimRedisService.exsits(deleteLockKey);
        if(deleteFlag){
            logger.info("RobotScreenBaseInfoAsync_174Vega.run record deleting");
            return null;
        }
        Date now = new Date();
        HistoryMsgSummaryQueryParam historyMsgSummaryQueryParam = new HistoryMsgSummaryQueryParam();
        historyMsgSummaryQueryParam.setUserPin(screenItemInfo.getPin());
        historyMsgSummaryQueryParam.setScreenItemId(screenItemInfo.getScreenItemId());
        historyMsgSummaryQueryParam.setPageNo(1);
        historyMsgSummaryQueryParam.setPageSize(3);
        historyMsgSummaryQueryParam.setEndTime(now);
        historyMsgSummaryQueryParam.setStartTime(DateUtil.addDays(now, -7));
        Pagination<HistoryMsgSummaryDocument> historyMsgSummaryDocumentPagination = screenToolExportRpc.queryChatHistoryMsgSumByES(historyMsgSummaryQueryParam);
        logger.info("RobotScreenBaseInfoAsync_174Vega.run historyMsgSummaryDocumentPagination={}", JsonUtil.toJSONString(historyMsgSummaryDocumentPagination));
        if (Objects.nonNull(historyMsgSummaryDocumentPagination) && CollectionUtil.isNotEmpty(historyMsgSummaryDocumentPagination.getData())) {
            StringBuilder summaryContent = new StringBuilder();
            summaryContent.append("过往本人咨询记录：\n");
            List<HistoryMsgSummaryDocument> data = historyMsgSummaryDocumentPagination.getData();
            for (int i = 0; i < data.size(); i++) {
                summaryContent.append(i + 1);
                summaryContent.append(". 对话内容");
                summaryContent.append(i + 1);
                summaryContent.append("\n");
                summaryContent.append("（1）对话时间：");
                summaryContent.append(DateUtil.formatDate(data.get(i).getStartTime(), "yyyy年MM月dd日"));
                summaryContent.append("\n");
                summaryContent.append("（2）对话内容：\n");
                summaryContent.append(data.get(i).getSummaryContent());
                summaryContent.append("\n");
            }
            JdhChatLlmBaseReqDto chatLlmBaseReqDto = buildJdhChatLlmBaseReqDto(screenItemInfo, summaryContent.toString());
            logger.info("RobotScreenBaseInfoAsync_174Vega.run chatLlmBaseReqDto={}", JsonUtil.toJSONString(chatLlmBaseReqDto));
            jdhChatLlmService.addChatMessages(chatLlmBaseReqDto);
        } else {
            logger.info("RobotScreenBaseInfoAsync_174Vega.run historyMsgSummaryDocumentPagination is empty");
        }
        return null;
    }

    private JdhChatLlmBaseReqDto buildJdhChatLlmBaseReqDto(ScreenItemInfo screenItemInfo, String content) {
        String chatCode = ScreenRecordUtil.getStringValueFromExtInfo(screenItemInfo.getRecordExtInfo(), "chatCode");
        if (StringUtil.isEmpty(chatCode)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String sceneCode = null;
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
        if (StringUtil.isNotBlank(config)) {
            Map<String, String> sceneMap = (Map<String, String>) JsonUtil.parseObject(config).get(screenItemInfo.getScreenItemId().toString());
            sceneCode = sceneMap.get(screenItemInfo.getChatBotPin());
        }
        if (StringUtil.isBlank(sceneCode)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        JdhChatLlmBaseReqDto reqDto = new JdhChatLlmBaseReqDto();
        reqDto.setPin(screenItemInfo.getPin());
        reqDto.setScene_code(sceneCode);
        reqDto.setChat_code(chatCode);
        reqDto.getMessage_list().add(new JdhChatLlmMessageDto(JdhChatLlmMessageDto.RoleEnum.user, content));
        //默认回复：“您可以针对这个商品或其他营养问题自由提问”
        reqDto.getMessage_list().add(new JdhChatLlmMessageDto(JdhChatLlmMessageDto.RoleEnum.assistant, "好的，我已经了解到您的过往咨询内容。"));
        return reqDto;
    }
}
