import com.shuangyin.ime.core.BinDict;
import com.shuangyin.ime.core.Candidate;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** 普查：8105 前 N 高频字在各自拼音键内的排名。 */
public class Survey2 {
    public static void main(String[] args) throws Exception {
        String assets = args[0];
        String freqFile = args[1];
        int N = args.length > 2 ? Integer.parseInt(args[2]) : 250;
        BinDict dict = new BinDict(new File(assets, "pinyin.bin"));
        List<Candidate> all = new ArrayList<Candidate>();
        dict.prefixDeep(0, "", 1000000, 1000000, 1000000, 1.0f, -1, all);
        Map<String, List<Candidate>> byKey = new TreeMap<String, List<Candidate>>();
        Map<String, Candidate> byWord = new HashMap<String, Candidate>();
        for (Candidate c : all) {
            byKey.computeIfAbsent(c.key, k -> new ArrayList<Candidate>()).add(c);
            Candidate old = byWord.get(c.word);
            if (old == null || c.weight > old.weight) byWord.put(c.word, c);
        }
        for (List<Candidate> l : byKey.values()) l.sort((a, b) -> b.weight - a.weight);

        Map<String, Double> best = new HashMap<String, Double>();
        Map<String, String> syl = new HashMap<String, String>();
        BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(freqFile), StandardCharsets.UTF_8));
        String line;
        while ((line = r.readLine()) != null) {
            if (line.isEmpty() || line.charAt(0) == '#') continue;
            String[] p = line.split("\t");
            if (p.length < 3) continue;
            try {
                double w = Double.parseDouble(p[2]);
                if (w > best.getOrDefault(p[0], -1.0)) { best.put(p[0], w); syl.put(p[0], p[1]); }
            } catch (NumberFormatException ignored) {}
        }
        r.close();

        List<String> top = new ArrayList<String>(best.keySet());
        top.sort((a, b) -> best.get(b).compareTo(best.get(a)));
        int bad = 0, miss = 0;
        List<String> badList = new ArrayList<String>();
        for (String ch : top.subList(0, Math.min(N, top.size()))) {
            Candidate c = byWord.get(ch);
            if (c == null) { System.out.println("缺失 " + ch); miss++; continue; }
            List<Candidate> l = byKey.get(c.key);
            int rank = 0;
            for (int i = 0; i < l.size(); i++) if (l.get(i).word.equals(ch)) { rank = i + 1; break; }
            if (rank > 12) { bad++; badList.add(ch + "(" + c.key + " r" + rank + "/" + l.size() + ")"); }
        }
        System.out.println("checked=" + Math.min(N, top.size()) + " miss=" + miss + " rank>12: " + bad);
        for (String b : badList) System.out.println("  <<< " + b);
    }
}
