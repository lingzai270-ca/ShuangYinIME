import com.shuangyin.ime.core.BinDict;
import com.shuangyin.ime.core.Candidate;
import com.shuangyin.ime.core.PinyinEngine;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** 离线探针：排查 xiangou 切分与 ji 单字缺失。 */
public class BugProbe {
    public static void main(String[] args) throws Exception {
        String assets = args.length > 0 ? args[0] : "app/assets";
        Set<String> syl = new HashSet<String>();
        BufferedReader r = new BufferedReader(new InputStreamReader(
                new FileInputStream(new File(assets, "syllables.txt")), StandardCharsets.UTF_8));
        String line;
        while ((line = r.readLine()) != null) {
            if (!line.trim().isEmpty()) syl.add(line.trim());
        }
        r.close();
        BinDict dict = new BinDict(new File(assets, "pinyin.bin"));
        PinyinEngine pe = new PinyinEngine(dict, syl);
        pe.setCatMask(127);

        String[] keys = {"ji", "xian", "xiang", "gou", "xiangou", "xiangu", "jiqiren"};
        for (String k : keys) {
            List<Candidate> ex = new java.util.ArrayList<Candidate>();
            dict.exact(0, k, 1000, 1.0f, ex);
            StringBuilder sb = new StringBuilder();
            for (Candidate c : ex) sb.append(c.word).append("(").append(c.weight).append("/").append(c.cat).append(") ");
            System.out.println("[exact " + k + "] n=" + ex.size() + " " + sb);
        }

        String[] qs = {"ji", "xian", "xiang", "xiangou"};
        for (String q : qs) {
            System.out.println("\n== query " + q + "  segments=" + pe.segmentForDisplay(q));
            List<Candidate> c = pe.query(q, true, true, 14, false);
            StringBuilder sb = new StringBuilder();
            for (Candidate x : c) sb.append(x.word).append("/").append(x.tones).append(" ");
            System.out.println("  normal: " + sb);
            List<Candidate> s = pe.query(q, true, true, 14, true);
            StringBuilder sb2 = new StringBuilder();
            for (Candidate x : s) sb2.append(x.word).append("(").append(x.weight).append(") ");
            System.out.println("  single: " + sb2);
        }

        // 直接在词条块里找「机」「限购」是否入库
        System.out.println("\n== 全表检索目标字/词 ==");
        java.util.List<Candidate> all = new java.util.ArrayList<Candidate>();
        dict.prefixDeep(0, "", 1000000, 1000000, 1000000, 1.0f, -1, all);
        for (String target : new String[]{"机", "限购", "机关", "机会", "手机", "购"}) {
            for (Candidate c : all) {
                if (c.word.equals(target)) {
                    System.out.println("  命中 " + target + " key=" + c.key + " weight=" + c.weight + " tones=" + c.tones);
                }
            }
        }
    }
}
