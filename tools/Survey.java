import com.shuangyin.ime.core.BinDict;
import com.shuangyin.ime.core.Candidate;

import java.io.File;
import java.util.*;

/** survey：常用单字在各自拼音键内的排名。 */
public class Survey {
    public static void main(String[] args) throws Exception {
        String assets = args.length > 0 ? args[0] : "app/assets";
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
        for (List<Candidate> l : byKey.values())
            l.sort((a, b) -> b.weight - a.weight);

        String common = "的一是在不了有人大我和国中上时地出会也对生可子那要以天没发你经口面方说他过子程家里后小么心而定走";
        String[] chars = common.split("");
        System.out.println("字  key  键内排名/键字数  weight");
        int bad = 0;
        for (String ch : chars) {
            if (ch.isEmpty()) continue;
            Candidate c = byWord.get(ch);
            if (c == null) { System.out.println(ch + "  缺失!"); bad++; continue; }
            List<Candidate> l = byKey.get(c.key);
            int rank = 0;
            for (int i = 0; i < l.size(); i++) if (l.get(i).word.equals(ch)) { rank = i + 1; break; }
            String mark = rank > 10 ? "  <<<" : "";
            if (rank > 10) bad++;
            System.out.println(ch + "  " + c.key + "  " + rank + "/" + l.size() + "  w=" + c.weight + mark);
        }
        System.out.println("bad=" + bad);
    }
}
