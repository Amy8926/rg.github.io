package com.campus.ai.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI 辅助能力实现
 * <p>
 * 默认是「规则 + 关键词」的本地实现，离线也能跑，适合毕设演示。
 * 如需接入真实大模型，只需在 analyze() 中替换为 HTTP 调用即可，例如：
 * <pre>
 *   POST https://api.xxx.com/v1/chat/completions
 *   body: {"model":"...","messages":[{"role":"user","content":"请对以下校园报修文本做故障分类(水电/网络/设备/保洁)、
 *          紧急等级(HIGH/MID/LOW)、20字摘要、并给出处理建议，输出 JSON：" + text}]}
 * </pre>
 * 返回字段保持一致：classify / level / summary / historyCase
 */
@Service
public class AiService {

    public Map<String, Object> analyze(String text) {
        String t = text == null ? "" : text;

        Map<String, Object> result = new HashMap<>();

        // 1. 故障分类 + 紧急等级
        String classify;
        String level;
        String historyCase;
        List<String> keywords = new ArrayList<>();

        if (containsAny(t, "漏水", "空调", "水管", "水龙头", "灯", "电路", "跳闸", "插座", "停电", "热水器")) {
            classify = "水电";
            level = containsAny(t, "漏水", "跳闸", "停电", "冒烟") ? "HIGH" : "MID";
            historyCase = "历史案例：空调漏水多为冷凝水管堵塞；跳闸需检查线路负载与漏电保护器";
            keywords.add("水电维修");
        } else if (containsAny(t, "网络", "断网", "网速", "WiFi", "wifi", "交换机", "路由器", "无法上网")) {
            classify = "网络";
            level = "MID";
            historyCase = "历史案例：交换机断电重启、更换网线水晶头后恢复";
            keywords.add("网络运维");
        } else if (containsAny(t, "投影", "电脑", "打印机", "屏幕", "设备", "门禁", "监控")) {
            classify = "设备";
            level = "LOW";
            historyCase = "历史案例：投影仪无法开机多为电源模块故障，打印机检查硒鼓与纸路";
            keywords.add("设备维护");
        } else if (containsAny(t, "垃圾", "卫生", "清理", "异味", "保洁")) {
            classify = "保洁";
            level = "LOW";
            historyCase = "历史案例：公共区域保洁一般 2 小时内响应";
            keywords.add("保洁");
        } else {
            classify = "其他";
            level = "MID";
            historyCase = "暂无高度相似的历史案例，建议管理员人工研判";
            keywords.add("综合");
        }

        // 2. 文本摘要（截取 + 清洗），真实项目可换成大模型摘要
        String summary = summarize(t);

        // 3. 派单建议（按分类映射维修班组）
        String suggestTeam = suggestTeam(classify);

        result.put("classify", classify);
        result.put("level", level);
        result.put("summary", summary);
        result.put("historyCase", historyCase);
        result.put("keywords", keywords);
        result.put("suggestTeam", suggestTeam);
        result.put("confidence", 0.85);
        return result;
    }

    private String summarize(String text) {
        String clean = text.replaceAll("[\\s\\u3000]+", " ").trim();
        if (clean.length() <= 40) {
            return clean;
        }
        return clean.substring(0, 40) + "...";
    }

    private String suggestTeam(String classify) {
        switch (classify) {
            case "水电":
                return "后勤维修一班（水电）";
            case "网络":
                return "后勤维修二班（网络）";
            case "设备":
                return "设备维护组";
            case "保洁":
                return "物业保洁组";
            default:
                return "后勤综合组";
        }
    }

    private boolean containsAny(String text, String... words) {
        for (String w : words) {
            if (text.contains(w)) {
                return true;
            }
        }
        return false;
    }
}
