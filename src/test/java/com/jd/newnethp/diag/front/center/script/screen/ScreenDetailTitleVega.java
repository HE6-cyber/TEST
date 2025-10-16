package com.jd.newnethp.diag.front.center.script.screen;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.export.dto.ButtonInfoDTO;
import com.jd.newnethp.diag.front.center.export.dto.ScreenBaseInfoDTO;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordPageParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.text.MessageFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Classname ScreenDetailTitleVega
 * @Description 检测工具-检测项详情-标题脚本
 * @Date 2023/8/15 6:14 下午
 * @Created by xuheng
 */
public class ScreenDetailTitleVega extends SingletonScript {
    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;
    //        @Value("${ducc-env}")
    @Value('${ducc-env}')
    private String env;

    private final static Map<Integer, String> roleNameMap = new HashMap(5);

    static {
        roleNameMap.put(1, "悦悦");
        roleNameMap.put(2, "晓可");
        roleNameMap.put(3, "Joyee");
        roleNameMap.put(4, "江涛");
        roleNameMap.put(5, "和君");
    }


    private final static Map<Integer, String> roleCardMap = new HashMap(5);

    static {
        roleCardMap.put(1, "https://img13.360buyimg.com/imagetools/jfs/t1/218047/40/33472/37429/660cfbb9Ff73a41c3/6842f73119a058ad.png");
        roleCardMap.put(2, "https://img13.360buyimg.com/imagetools/jfs/t1/172102/40/43774/37806/660ce78aF31da24fe/a7f8902822f72701.png");
        roleCardMap.put(3, "https://img14.360buyimg.com/imagetools/jfs/t1/160349/5/40184/39052/660ce78dF2a78ad12/e5bab41dcf3837b8.png");
        roleCardMap.put(4, "https://img10.360buyimg.com/imagetools/jfs/t1/237780/15/15262/38100/660ce787Fc1124ee7/b9573f07ac96dab3.png");
        roleCardMap.put(5, "https://img11.360buyimg.com/imagetools/jfs/t1/148740/30/42882/37459/660ce783F07608dfc/06ea74c26685115e.png");
    }

    private final static Map<Integer, String> roleFloatCardMap = new HashMap(5);

    static {
        roleFloatCardMap.put(1, "https://img13.360buyimg.com/imagetools/jfs/t1/218047/40/33472/37429/660cfbb9Ff73a41c3/6842f73119a058ad.png");
        roleFloatCardMap.put(2, "https://img13.360buyimg.com/imagetools/jfs/t1/172102/40/43774/37806/660ce78aF31da24fe/a7f8902822f72701.png");
        roleFloatCardMap.put(3, "https://img14.360buyimg.com/imagetools/jfs/t1/160349/5/40184/39052/660ce78dF2a78ad12/e5bab41dcf3837b8.png");
        roleFloatCardMap.put(4, "https://img10.360buyimg.com/imagetools/jfs/t1/237780/15/15262/38100/660ce787Fc1124ee7/b9573f07ac96dab3.png");
        roleFloatCardMap.put(5, "https://img11.360buyimg.com/imagetools/jfs/t1/148740/30/42882/37459/660ce783F07608dfc/06ea74c26685115e.png");
    }

    private final static Map<Integer, String> posterMap = new HashMap(5);

    static {
        posterMap.put(1, "https://img11.360buyimg.com/imagetools/jfs/t1/220202/31/36528/434081/65f83524Fe80e4311/b48b5655035b49d5.png");
        posterMap.put(2, "https://img11.360buyimg.com/imagetools/jfs/t1/244541/30/6085/441414/65f83524Fbf5b3c74/7ffdd04ea34892e2.png");
        posterMap.put(3, "https://img14.360buyimg.com/imagetools/jfs/t1/183060/31/45464/442749/66433bf4F55335da5/3cd49650199f57ac.png");
        posterMap.put(4, "https://img10.360buyimg.com/imagetools/jfs/t1/104025/11/48505/404788/65f83525F4d7722b6/a94961a896e80896.png");
        posterMap.put(5, "https://img11.360buyimg.com/imagetools/jfs/t1/157282/17/39658/437881/65f8351eFc705e2d6/dbca15fb7ba9a3d4.png");
    }

    private final static Map<Integer, String> immersiveMap = new HashMap(5);

    static {
        immersiveMap.put(1, "https://img12.360buyimg.com/imagetools/jfs/t1/233340/27/15458/28325/660d123eFacebc6ff/3aed0b257900f061.png");
        immersiveMap.put(2, "https://img10.360buyimg.com/imagetools/jfs/t1/217127/16/39049/27452/660d1239F424a6f22/afea5655ca7afc51.png");
        immersiveMap.put(3, "https://img11.360buyimg.com/imagetools/jfs/t1/216556/33/39245/27473/660d1235F9562db64/33dc07ad20f88117.png");
        immersiveMap.put(4, "https://img12.360buyimg.com/imagetools/jfs/t1/187086/37/43104/27369/660d1240Ff1f78baf/4e2c1f19e8b8b1f0.png");
        immersiveMap.put(5, "https://img12.360buyimg.com/imagetools/jfs/t1/179041/7/44542/27459/660d123bFafa00180/ef35eeb29f702b21.png");
    }

    @Override
    public Object run(Binding binding) {
        logger.info("ScreenDetailTitleVega-->inter");
        try {
            Object paramObj = binding.getVariable("param");
            Object userPin = binding.getVariable("userPin");
            Object screenBaseInfoDTO = binding.getVariable("screenBaseInfoDTO");
            if (Objects.isNull(paramObj)) {
                logger.error("ScreenDetailTitleVega paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            ScreenItemInfo info = (ScreenItemInfo) paramObj;
            String pin = (String) userPin;
            ScreenBaseInfoDTO dto = (ScreenBaseInfoDTO) screenBaseInfoDTO;
            logger.info("ScreenDetailTitleVega dto:{}", JsonUtil.toJSONString(dto));
            logger.info("ScreenDetailTitleVega param:{}", JsonUtil.toJSONString(info));

            Map<String, Object> objectMap = info.getScreenDetailsExt().get("screenTitle");
            if (MapUtils.isEmpty(objectMap)) {
                return null;
            }
            dto.setIntroduceCardButton(buildButton(pin, info, objectMap));
            dto.setIntroduceCardText(buildText(pin, info, objectMap));
            dto.setIntroduceCardUrl(objectMap.get("introduceCardUrl") != null ? objectMap.get("introduceCardUrl").toString() : null);
            dto.setIntroduceFloatCardUrl(objectMap.get("introduceFloatCardUrl") != null ? objectMap.get("introduceFloatCardUrl").toString() : null);

            //获取角色信息，角色映射头图
            final Integer role = dto.getRole();
            if (Objects.nonNull(role)) {
                dto.setIntroduceCardUrl(roleCardMap.get(role));
                dto.setIntroduceFloatCardUrl(roleFloatCardMap.get(role));
                dto.getExtInfo().put("immersiveImgUrl", roleCardMap.get(role));
                dto.getExtInfo().put("immersiveFloatImgUrl", roleFloatCardMap.get(role));

                if (MapUtils.isEmpty(dto.getExtInfo())) {
                    Map<String, Object> map = new HashMap<>();
                    map.put("poster", posterMap.get(role));
                    dto.setExtInfo(map);
                } else {
                    dto.getExtInfo().put("poster", posterMap.get(role));
                }
            }

        } catch (Exception e) {
            logger.error("ScreenDetailTitleVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SCREENDETAILTITLEVEGA_ERROR, String.format("ScreenDetailTitleVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return null;
    }

    private ButtonInfoDTO buildButton(String pin, ScreenItemInfo info, Map<String, Object> objectMap) {
        ButtonInfoDTO dto = null;
        if (StringUtil.isBlank(pin) || info == null || !objectMap.containsKey("historyRecord")) {
            return null;
        }

        List<ScreenRecordDTO> list = ListScreenRecord(pin, info);

        if (CollectionUtil.isNotEmpty(list)) {
            dto = new ButtonInfoDTO();
            dto.setName("检测记录");
            dto.setButtonPosition("2");
            dto.setJumpUrl("https://laputa.healthjd.com/Skin-detection/skinDetection/skindetectionlist?screenItemId=" + info.getScreenItemId());
            if ("yfb".equals(env)) {
                dto.setJumpUrl("https://laputa-yf.healthjd.com/Skin-detection/skinDetection/skindetectionlist?screenItemId=" + info.getScreenItemId());
            }
            dto.setIconUrl("https://img11.360buyimg.com/imagetools/jfs/t1/176823/28/37532/297/64f986c9Ff2092da7/7fd02450a5f2f7dd.png");
            dto.setType(3);
            dto.setStatus(1);
            dto.setJumpType(1);
        }

        return dto;
    }

    private String buildText(String pin, ScreenItemInfo info, Map<String, Object> objectMap) {
        if (info == null || !objectMap.containsKey("introduceCardText")) {
            return null;
        }
        String peopleNum = getScreenCount(pin, info);
        if (StringUtil.isBlank(peopleNum)) {
            return null;
        }
        String introduceCardText = objectMap.get("introduceCardText").toString();
        introduceCardText = MessageFormat.format(introduceCardText, peopleNum);
        return introduceCardText;
    }

    private List<ScreenRecordDTO> ListScreenRecord(String pin, ScreenItemInfo info) {
        List<ScreenRecordDTO> data = null;

        if (StringUtil.isNotEmpty(pin)) {
            ScreenRecordPageParam param = new ScreenRecordPageParam();
            param.setUserPin(pin);
            param.setScreenItemIds(info.getScreenItemIds());
            param.setIndex(1);
            param.setPageSize(1);
            param.setScreenStatus(2);

            Pagination<ScreenRecordDTO> pagination = screenToolExportRpc.pageListScreenRecord(param);
            if (pagination != null && CollectionUtil.isNotEmpty(pagination.getData())) {
                data = pagination.getData();
            }
        }
        return data;

    }

    private String getScreenCount(String pin, ScreenItemInfo info) {
        ScreenRecordPageParam param = new ScreenRecordPageParam();
        param.setUserPin(pin);
        param.setScreenItemIds(info.getScreenItemIds());
        Long count = screenToolExportRpc.countScreen(param);
        if (count < 1) {
            return "";
        }
        return count + "+";
    }

}
