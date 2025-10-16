package com.jd.newnethp.diag.front.center.test.chatbot;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.lme.client.api.domain.read.response.LabelIcon;
import com.jd.lme.client.api.domain.read.response.LabelResult;
import com.jd.m.core.rank.client.dto.gather.revert.RevertItem;
import com.jd.m.core.rank.client.dto.gather.revert.RevertParam;
import com.jd.m.core.rank.client.dto.gather.revert.RevertQuery;
import com.jd.m.core.rank.client.dto.gather.revert.RevertRank;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.common.utils.ChatbotConfigPropertyUtil;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.product.LmeLabelReadApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.RankInfoGatherServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AlgorithmicAtomicInterfaceComponent;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

public class NutrSkuEvaluationAndRankTest extends SingletonScript {
    @Autowired
    private AlgorithmicAtomicInterfaceComponent algorithmicAtomicInterfaceComponent;
    @Autowired
    private RankInfoGatherServiceRpc rankInfoGatherServiceRpc;
    @Autowired
    private LmeLabelReadApiRpc lmeLabelReadApiRpc;
    @Autowired
    private ChatbotConfigPropertyUtil propertyUtil;
    @Autowired
    private BrowseHistoryApiRpc browseHistoryApiRpc;
    private final static Map<Integer, String> RANK_INFO_MAP = new HashMap<>();

    static {
        RANK_INFO_MAP.put(10, "热卖榜");
        RANK_INFO_MAP.put(8, "数据趋势榜");
        RANK_INFO_MAP.put(13, "金榜");
        RANK_INFO_MAP.put(16, "折扣榜");
        RANK_INFO_MAP.put(19, "好评榜");
        RANK_INFO_MAP.put(22, "回购榜");
    }

    @Override
    public Object run(Binding binding) {
        logger.info("NutrSkuEvaluationAndRankTest -> run | binding:{}", JSON.toJSONString(binding));
        String skus = "[100000381997, 100000066795, 100000319740, 100000047194, 100000538932, 100000440929, 100000343404, 100000381995, 100000382005, 100000284431, 100000203130, 100000066797, 100000347348, 100000430886, 100000343382, 100000343358, 100000706587, 100000066211, 100000603959, 100000769482, 100000692449, 100000692373, 100000805011, 100000559086, 100000810574, 100000989201, 100000455711, 100000789664, 100000989217, 100001036136, 100001235178, 100000810558, 100001263664, 100001310191, 100001411517, 100001133979, 100001551040, 100001517366, 100000989221, 100001517364, 100001692609, 100001712012, 100001712036, 100001569567, 100001235180, 100001712471, 100001235210, 100001712042, 100001703193, 100000343372, 100000104551, 100001809837, 100001235212, 100000789464, 100001904707, 100001928899, 100001893796, 100000989195, 100002115107, 100002100800, 100002100834, 100002100882, 100002193013, 100002004223, 100002193021, 100002100836, 100002193019, 100002349860, 100002382143, 100002382139, 100002003431, 100002100494, 100001893832, 100002419772, 100002382155, 100001864806, 100002462392, 100002481784, 100002003429, 100002506689, 100002382135, 100002481754, 100002585936, 100002315534, 100002642108, 100002622960, 100001864842, 100002003419, 100002154197, 100002798780, 100002820062, 100002689996, 100002721673, 100002349902, 100002651268, 100002821726, 100002878589, 100002921737, 100002585658, 100002872062, 100003060505, 100002921741, 100002878573, 100002841179, 100002747306, 100003179571, 100003200872, 100003179577, 100003200878, 100003086983, 100003200896, 100002724623, 100002722795, 100003200874, 100002963711, 100003200898, 100003339227, 100003370607, 100003392533, 100003392529, 100003392571, 100003423840, 100003392531, 100003444986, 100003579740, 100000958798, 100003579738, 100002963713, 100003579766, 100003579830, 100003357283, 100003559514, 100003212003, 100003597153, 100003809585, 100003540267, 100003893557, 100003827464, 100003579832, 100003615005, 100003998411, 100003998478, 100003962995, 100003882132, 100003559548, 100003908211, 100003043680, 100003987023, 100003989281, 100003962705, 100004262218, 100004185247, 100004328899, 100004075569, 100004337609, 100004323202, 100004337603, 100004337601, 100004328909, 100004378143, 100004421976, 100004185249, 100004262248, 100004377907, 100004337605, 100004172342, 100004361455, 100004442017, 100004361451, 100003962419, 100004456067, 100004478195, 100004422072, 100004478197, 100004400205, 100004478211, 100004478209, 100004478193, 100004502669, 100004361453, 100004502685, 100004478207, 100004502675, 100004502687, 100004502677, 100004765749, 100004262540, 100004494182, 100004770129, 100004765733, 100004767701, 100004765739, 100004891742, 100004610719, 100004934046, 100004986676, 100004698170, 100004796631, 100004588216, 100004494186, 100004807239, 100005187866, 100005050244, 100005202324, 100005172626, 100005300951, 100005223517, 100005153127, 100004807231, 100005375661, 100005311666, 100005378882, 100005245203, 100005301007, 100005333986, 100005376369, 100005375663, 100005399135, 100005202260, 100005527960, 100005527964, 100005495052, 100005172600, 100004878471, 100005528028, 100005554384, 100005528026, 100005528008, 100005528006, 100005583339, 100005583335, 100005597650, 100005593501, 100005597580, 100005597586, 100004807229, 100005527962, 100005597662, 100005597684, 100005687830, 100005913745, 100005936796, 100005597652, 100005855979, 100006008626, 100006008594, 100005764418, 100006008592, 100005996351, 100005855975, 100006008620, 100005665649, 100005960387, 100005739776, 100006044772, 100004212393, 100005650783, 100005996353, 100006066897, 100006120365, 100006136767, 100006157375, 100006274474, 100006136769, 100006089494, 100006326665, 100006212731, 100006283143, 100006157381, 100006157367, 100006342057, 100006249109, 100006157385, 100006342051, 100006357546, 100006382711, 100006406845, 100006374335, 100006406839, 100006428593, 100006357550, 100006428599, 100006406851, 100006315035, 100006389915, 100006428583, 100006433338, 100006374339, 100006357588, 100006433354, 100006458673, 100006560934, 100006428595, 100006612075, 100006612087, 100006500531, 100006342049, 100006614055, 100006525583, 100006576190, 100006612093, 100006612097, 100006612089, 100006630480, 100006567486, 100006630474, 100006500541, 100006630508, 100006715019, 100006715021, 100006612085, 100006433348, 100006732018, 100006733102, 100006748849, 100006664669, 100006733088, 100006683275, 100006630512, 100006733080, 100006732024, 100006733086, 100006630514, 100006785098, 100006731994, 100006927213, 100006433352, 100006785096, 100006748823, 100006785112, 100006932428, 100007002735, 100007049589, 100006955757, 100007002771, 100007118677, 100007184123, 100007312955, 100007234764, 100007316486, 100007181360, 100007272127, 100007075158, 100007126461, 100007126467, 100007126483, 100007272145, 100007484040, 100007466652, 100007467658, 100006927279, 100007324164, 100007484038, 100007420471, 100007484036, 100007217733, 100007484050, 100007484064, 100007484052, 100007484070, 100007484074, 100007324168, 100007484066, 100007555483, 100007609182, 100007531790, 100007549679, 100007568261, 100007556757, 100007568383, 100007565100, 100007549681, 100007625735, 100007324166, 100007339613, 100007564632, 100007625939, 100007609186, 100007692500, 100007529787, 100007639617, 100007692528, 100007720184, 100007556767, 100007625779, 100007758475, 100007709751, 100007764340, 100007764356, 100007807643, 100007813700, 100007807647, 100007813712, 100007813716, 100007651966, 100007764338, 100007651984, 100007764314, 100007813718, 100007813728, 100007653022, 100007813732, 100007813730, 100007813744, 100007813740, 100007857055, 100007813746, 100007857029, 100007813736, 100007834233, 100007857037, 100007720168, 100007813752, 100007807421, 100007813748, 100007934361, 100007877690, 100007912791, 100007912821, 100007857053, 100007991999, 100007992761, 100007991169, 100008028556, 100008028596, 100008028558, 100008028582, 100007979659, 100008056889, 100007991171, 100008102061, 100008160764, 100008217855, 100008339368, 100008339318, 100007912789, 100008383276, 100008169356, 100008292821, 100008348000, 100008227360, 100008365481, 100008365477, 100007991157, 100008383300, 100008423134, 100008339322, 100008383324, 100008423154, 100008449861, 100008015153, 100008564562, 100008449883, 100008564550, 100008613731, 100008056853, 100008461775, 100008513701, 100008636710, 100008723283, 100008125100, 100008721381, 100007807445, 100008423136, 100008564582, 100008782895, 100008893429, 100008921533, 100008782871, 100008885457, 100008782893, 100008873505, 100008885471, 100008951053, 100008885503, 100008928033, 100008873503, 100008894153, 100008879139, 100008885459, 100008953933, 100008953949, 100009068849, 100009112740, 100009041761, 100008807957, 100008348002, 100009053011, 100009133314, 100009133316, 100008499374, 100009124427, 100009133310, 100009169431, 100009133678, 100009176274, 100009176322, 100007985502, 100009251177, 100009041781, 100009068851]";
        List<Long> skuIds = JsonUtil.parseArray(skus,Long.class);
        List<Long> evaluateSkuIds = new ArrayList<>();
        List<Long> rankSkuIds = new ArrayList<>();
        List<Long> rightsSkuIds = new ArrayList<>();
        String userPin = "hyxinren05";
        for (Long skuId : skuIds) {
            String skuIdStr = String.valueOf(skuId);
            if (hasLabel(skuIdStr, userPin)) {
                rightsSkuIds.add(skuId);
            }
            if (hasRank(skuIdStr, userPin)) {
                rankSkuIds.add(skuId);
            }
            if (hasEvaluation(skuIdStr)) {
                evaluateSkuIds.add(skuId);
            }
        }
        JSONObject result = new JSONObject();
        result.put("评价", evaluateSkuIds);
        result.put("榜单", rankSkuIds);
        result.put("权益", rightsSkuIds);
        logger.info("NutrSkuEvaluationAndRankTest run, result:{}", JsonUtil.toJSONString(result));
        return result;
    }

    private boolean hasRank(String skuId, String userPin) {

        Map<String, ProductInfo> productInfoBySkuIds = browseHistoryApiRpc.getProductInfoIncludePrice(Collections.singletonList(skuId), userPin);
        //调用排行榜信息
        RevertParam revertParam = buildRevertParam(productInfoBySkuIds, skuId);
        RevertRank revertRank = rankInfoGatherServiceRpc.batchGetReverts(revertParam);
        //组装卡片
        if (Objects.nonNull(revertRank) && Objects.nonNull(revertRank.getItemMap())) {
            RevertItem minRankItem = revertRank.getItemMap().getOrDefault(skuId, Collections.emptyList()).stream()
                    .min(Comparator.comparingInt(RevertItem::getRankNum))
                    .orElse(null);
            if (minRankItem != null && RANK_INFO_MAP.containsKey(minRankItem.getRankTypeInt())) {
                return true;
            }
        }
        return false;
    }

    private boolean hasEvaluation(String skuId) {
        String x_request_id = UUID.randomUUID().toString();
        Map<String, Object> modelParameter = new HashMap<>();
        modelParameter.put("app_key", propertyUtil.getJdh_model_gateway_appKey());
        modelParameter.put("method", "jdh.component.summary.comment_summary");
        Map<String, Object> parameter1 = new HashMap<>();
        Map<String, Object> input = new HashMap<>();
        Map<String, Object> message_communicate = new HashMap<>();
        message_communicate.put("app_key", propertyUtil.getJdh_model_gateway_appKey());
        message_communicate.put("x_request_id", x_request_id);
        JSONObject parameter2 = new JSONObject();
        input.put("message_communicate", message_communicate);
        List<JSONObject> sku_info_list = new ArrayList<>();
        JSONObject skuO = new JSONObject();
        skuO.put("sku_id", skuId);
        //skuO.put("sku_id","100000381997");
        sku_info_list.add(skuO);
        parameter2.put("sku_info_list", sku_info_list);
        message_communicate.put("parameter", parameter2);
        parameter1.put("input", input);
        modelParameter.put("parameter", parameter1);
        modelParameter.put("x_request_id", x_request_id);

        List<JSONObject> skuCommentSummary = algorithmicAtomicInterfaceComponent.getSkuCommentSummary(modelParameter, propertyUtil.getJdh_model_gateway_url() + "/biz/router");
        if (CollectionUtil.isNotEmpty(skuCommentSummary)) {
            Optional<JSONObject> skuSummary = skuCommentSummary.stream().filter(s ->Objects.nonNull(s) && !s.isEmpty() && s.containsKey("商品口碑")).findFirst();
            if (skuSummary.isPresent()) {
                return skuSummary.get().containsKey("商品口碑");
            }
        }
        return false;
    }


    private RevertParam buildRevertParam(Map<String, ProductInfo> productInfoBySkuIds, String skuId) {
        RevertParam param = new RevertParam();
        List<RevertQuery> queries = new ArrayList<>();

        RevertQuery query = new RevertQuery();
        query.setSkuId(skuId);
        query.setCid1(String.valueOf(productInfoBySkuIds.get(skuId).getCid1()));
        query.setCid2(String.valueOf(productInfoBySkuIds.get(skuId).getCid2()));
        query.setCid3(String.valueOf(productInfoBySkuIds.get(skuId).getCatid()));
        queries.add(query);

        param.setQuerys(queries);
        return param;
    }

    private boolean hasLabel(String skuId, String userPin) {
        Map<String, LabelResult> labelResultMap = lmeLabelReadApiRpc.listLabel(skuId, userPin);
        if (Objects.isNull(labelResultMap) || labelResultMap.isEmpty()) {
            return false;
        }
        if (labelResultMap.containsKey("tsfw")) {
            LabelResult tsfw = labelResultMap.get("tsfw");
            Optional<LabelIcon> labelOp = tsfw.getIcons().stream().filter(t -> t.getCode().equals("s203") || t.getCode().equals("p181")).findFirst();
            return labelOp.isPresent();
        }
        return false;
    }
}
