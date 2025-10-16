package com.jd.newnethp.diag.front.center.script.screen.sse._173;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.atop.pet.api.mo.pet.PetPetInfo;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.rpc.pet.PetPetReadServiceProviderRpc;
import com.jd.newnethp.diag.message.center.export.constant.dongdong.ImMsgTypeEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @author lijinzhao6
 * @description: 宠医开屏脚本
 * @date 2025/7/14 11:06
 */
public class FrontFassRobotPetOpenScreenCard_173Vega extends SingletonScript {

    @Autowired
    private PetPetReadServiceProviderRpc petPetReadServiceProviderRpc;

    private static final List<String> NO_PET_QUESTIONS = new ArrayList<>();
    private static final List<String> CAT_PET_QUESTIONS = new ArrayList<>();
    private static final List<String> DOG_PET_QUESTIONS = new ArrayList<>();
    private static final List<String> OTHER_PET_QUESTIONS = new ArrayList<>();

    static {
        NO_PET_QUESTIONS.add("新手如何避免买到星期猫？");
        NO_PET_QUESTIONS.add("几个月的狗狗最适合带回家？");
        NO_PET_QUESTIONS.add("新手养宠前的准备");
        NO_PET_QUESTIONS.add("如何养好水族？");
        NO_PET_QUESTIONS.add("怎么判断自己适合养啥宠物？");
        NO_PET_QUESTIONS.add("不同性格适合养什么宠物？");
        NO_PET_QUESTIONS.add("养宠需要考虑气候条件吗？");
        NO_PET_QUESTIONS.add("养宠需要考虑时间成本吗？");
        NO_PET_QUESTIONS.add("哪些渠道买狗最合适");
        NO_PET_QUESTIONS.add("狗狗领养时的注意事项");
        NO_PET_QUESTIONS.add("养猫咪需要哪些花费？");
        NO_PET_QUESTIONS.add("养狗有哪些花费项目？");
        NO_PET_QUESTIONS.add("对猫毛过敏还能养猫吗？");
        NO_PET_QUESTIONS.add("哪些品种的狗狗适合上班族？");
        NO_PET_QUESTIONS.add("什么是星期猫、星期狗？");
        NO_PET_QUESTIONS.add("城市不让养的大型犬、烈性犬有哪些？");
        NO_PET_QUESTIONS.add("养猫和养狗有什么区别");
        NO_PET_QUESTIONS.add("怎么养狗不容易生病？");
        NO_PET_QUESTIONS.add("怎么样猫不容易生病？");
        NO_PET_QUESTIONS.add("如何判断我是否适合养猫？");
        NO_PET_QUESTIONS.add("如何判断我是否适合养狗？");


        CAT_PET_QUESTIONS.add("猫咪不能接触哪些植物？");
        CAT_PET_QUESTIONS.add("如何让猫咪生活得没有压力");
        CAT_PET_QUESTIONS.add("猫咪乱尿该怎么办？");
        CAT_PET_QUESTIONS.add("猫咪外伤如何处理？");
        CAT_PET_QUESTIONS.add("猫咪测量体温的方法");
        CAT_PET_QUESTIONS.add("猫咪打疫苗前应该注意哪些事项");
        CAT_PET_QUESTIONS.add("猫咪去医院检查前，需做准备工作吗？");
        CAT_PET_QUESTIONS.add("有没有让猫咪主动吃药的方法？");
        CAT_PET_QUESTIONS.add("猫咪常见的眼部疾病&处理样式");
        CAT_PET_QUESTIONS.add("猫咪鼻子有什么作用？");
        CAT_PET_QUESTIONS.add("猫咪多大年龄适合做绝育");
        CAT_PET_QUESTIONS.add("猫咪的基本营养需求");
        CAT_PET_QUESTIONS.add("小猫怎么驱虫");
        CAT_PET_QUESTIONS.add("影响猫咪排泄行为的因素");


        DOG_PET_QUESTIONS.add("如何判断狗狗的健康状况");
        DOG_PET_QUESTIONS.add("怎么鉴定狗狗是否纯种");
        DOG_PET_QUESTIONS.add("能自己给狗狗做检查吗？");
        DOG_PET_QUESTIONS.add("狗狗疫苗需要每年注射吗");
        DOG_PET_QUESTIONS.add("狗狗身上有跳蚤怎么办");
        DOG_PET_QUESTIONS.add("狗狗绝育和去势有什么区别");
        DOG_PET_QUESTIONS.add("多大年龄适合做绝育");
        DOG_PET_QUESTIONS.add("狗狗什么时候发情");
        DOG_PET_QUESTIONS.add("狗狗怀孕期间怎么补钙");
        DOG_PET_QUESTIONS.add("狗狗换粮食有哪些注意事项");
        DOG_PET_QUESTIONS.add("狗狗不爱洗澡怎么办");
        DOG_PET_QUESTIONS.add("狗狗需要梳毛吗");
        DOG_PET_QUESTIONS.add("狗狗口臭该怎么办");
        DOG_PET_QUESTIONS.add("怎么给狗狗喂药");

        OTHER_PET_QUESTIONS.add("如何确保宠物在外的安全性？");
        OTHER_PET_QUESTIONS.add("如何与宠物增进感情？");
        OTHER_PET_QUESTIONS.add("宠物在公共场所需要注意哪些规范？");
        OTHER_PET_QUESTIONS.add("如何训练宠物养成良好的行为习惯？");
        OTHER_PET_QUESTIONS.add("宠物为什么要定期接种疫苗？");
    }


    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassRobotPetOpenScreenCard_173Vega -> run:{}", JSON.toJSONString(binding));
        Object screenRecordIdObj = binding.getVariable("screenRecordId");
        if (Objects.isNull(screenRecordIdObj)) {
            logger.error("FrontFassRobotPetOpenScreenCard_173Vega screenRecordId is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Object pinObj = binding.getVariable("pin");
        if (Objects.isNull(pinObj)) {
            logger.error("FrontFassRobotPetOpenScreenCard_173Vega pin is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        String userPin = (String) pinObj;
        Long recordId = (Long) screenRecordIdObj;
        final List<PetPetInfo> userPets = petPetReadServiceProviderRpc.getUserPets(userPin);
        List<String> questions = new ArrayList<>();

        final Integer judged = judgeUserHasDogAndCat(userPets);
        if (judged == 0) {
            questions = getRandomQuestions(NO_PET_QUESTIONS);
        }
        if (judged == 1) {
            List<String> list = new ArrayList<>();
            list.addAll(CAT_PET_QUESTIONS);
            list.addAll(DOG_PET_QUESTIONS);
            questions = getRandomQuestions(list);
        }
        if (judged == 2) {
            questions = getRandomQuestions(CAT_PET_QUESTIONS);
        }
        if (judged == 3) {
            questions = getRandomQuestions(DOG_PET_QUESTIONS);
        }
        if (judged == 4) {
            questions = getRandomQuestions(OTHER_PET_QUESTIONS);
        }

        JSONObject result = new JSONObject();

        result.put("msgType", ImMsgTypeEnum.TEMPLATE2.getCode());
        result.put("nativeId", "00010209");
        //result.put("screenText", "Hi，我是宠物医生小牧，有任何宠物健康、喂养问题，都可以和我聊聊哦~");
        result.put("screenText", "");
        result.put("templateData", Collections.singletonList(buildGuessAskCard(questions)));
        return result;
    }

    private List<String> getRandomQuestions(List<String> questions) {
        List<String> randomQuestions = new ArrayList<>(questions);
        Collections.shuffle(randomQuestions);
        randomQuestions = randomQuestions.subList(0, 3);
        return randomQuestions;
    }

    private Integer judgeUserHasDogAndCat(List<PetPetInfo> userPets) {
        //没有宠物
        if (CollectionUtil.isEmpty(userPets)) {
            return 0;
        }

        final Optional<PetPetInfo> cat = userPets.stream().filter(x -> Objects.equals(x.getTopCategoryCode(), 1)).findFirst();
        final Optional<PetPetInfo> dog = userPets.stream().filter(x -> Objects.equals(x.getTopCategoryCode(), 2)).findFirst();

        //猫狗都有
        if (cat.isPresent() && dog.isPresent()) {
            return 1;
        }
        //只有猫
        if (cat.isPresent()) {
            return 2;
        }
        //只有狗
        if (dog.isPresent()) {
            return 3;
        }

        //其他
        return 4;
    }


    private JSONObject buildGuessAskCard(List<String> queList) {
        if (CollectionUtil.isEmpty(queList)) {
            return null;
        }
        final List<JSONObject> jsonObjects = buildSkuConsultItems(queList);

        JSONObject card = new JSONObject();
        card.put("items", jsonObjects);
        card.put("title", "养宠指南");
        card.put("subTitle", "提供养宠知识，助您科学喂养，使毛孩子健康无忧");
        card.put("nativeId", "00010209");
        //card.put("icon", "https://img30.360buyimg.com/img/jfs/t1/292073/3/17184/542/68750cf7F75e0c37a/da41dc4f4e9d73ad.png");
        return card;
    }


    private List<JSONObject> buildSkuConsultItems(List<String> queList) {
        if (CollectionUtil.isEmpty(queList)) {
            return null;
        }

        List<JSONObject> result = new ArrayList<>();
        for (String s : queList) {
            if (StringUtil.isBlank(s)) {
                continue;
            }
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("text", s);
            jsonObject.put("clickType", "event");
            jsonObject.put("highlightColor", "00b4c4");

            result.add(jsonObject);
        }
        return result;
    }


}
