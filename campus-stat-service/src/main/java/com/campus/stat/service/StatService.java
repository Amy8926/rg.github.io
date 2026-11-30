package com.campus.stat.service;

import com.campus.stat.feign.WorkOrderClient;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class StatService {

    @Resource
    private WorkOrderClient workOrderClient;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    public Map<String, Object> dashboard() {
        List<Map<String, Object>> orders;
        try {
            orders = workOrderClient.all().getData();
        } catch (Exception e) {
            orders = Collections.emptyList();
        }
        if (orders == null) {
            orders = Collections.emptyList();
        }

        int total = orders.size();
        int waitDispatch = 0, waitAccept = 0, repairing = 0, waitEvaluate = 0, finished = 0, canceled = 0;
        int scoreSum = 0, scoreCount = 0;
        double hoursSum = 0;
        int hoursCount = 0;
        Map<String, Integer> typeDist = new LinkedHashMap<>();
        Map<String, Integer> levelDist = new LinkedHashMap<>();

        for (Map<String, Object> o : orders) {
            String status = str(o.get("orderStatus"));
            switch (status) {
                case "WAIT_DISPATCH": waitDispatch++; break;
                case "WAIT_ACCEPT": waitAccept++; break;
                case "REPAIRING": repairing++; break;
                case "WAIT_EVALUATE": waitEvaluate++; break;
                case "FINISHED": finished++; break;
                case "CANCELED": canceled++; break;
                default: break;
            }
            String classify = str(o.get("aiClassify"));
            if (!classify.isEmpty()) {
                typeDist.merge(classify, 1, Integer::sum);
            }
            String level = str(o.get("aiLevel"));
            if (!level.isEmpty()) {
                levelDist.merge(level, 1, Integer::sum);
            }
            Object score = o.get("score");
            if (score != null) {
                scoreSum += Integer.parseInt(score.toString());
                scoreCount++;
            }
            // 平均维修时长：创建 -> 完成
            String ct = str(o.get("createTime"));
            String ft = str(o.get("finishTime"));
            if (!ct.isEmpty() && !ft.isEmpty()) {
                try {
                    LocalDateTime c = LocalDateTime.parse(ct.substring(0, 19), FMT);
                    LocalDateTime f = LocalDateTime.parse(ft.substring(0, 19), FMT);
                    hoursSum += Duration.between(c, f).toMinutes() / 60.0;
                    hoursCount++;
                } catch (Exception ignore) {
                }
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", total);
        result.put("waitDispatch", waitDispatch);
        result.put("waitAccept", waitAccept);
        result.put("repairing", repairing);
        result.put("waitEvaluate", waitEvaluate);
        result.put("finished", finished);
        result.put("canceled", canceled);
        // 完成率 = 已闭环 / 总数
        result.put("finishRate", total == 0 ? 0 : Math.round(finished * 1000.0 / total) / 10.0);
        result.put("avgScore", scoreCount == 0 ? 0 : Math.round(scoreSum * 10.0 / scoreCount) / 10.0);
        result.put("avgHours", hoursCount == 0 ? 0 : Math.round(hoursSum * 10.0 / hoursCount) / 10.0);
        result.put("typeDist", typeDist);
        result.put("levelDist", levelDist);
        return result;
    }

    private String str(Object o) {
        return o == null ? "" : o.toString();
    }
}
