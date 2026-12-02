import com.shuangyin.ime.core.*;
import java.io.File; import java.util.*;
public class DpChk {
    public static void main(String[] a) throws Exception {
        BinDict d = new BinDict(new File(a[0], "pinyin.bin"));
        String[] keys = {"wo", "bu", "zhi", "dao", "zhidao", "buzhi", "bu zhidao".replace(" ",""),
                "gong", "he", "guo", "gonghe", "heguo", "gongheguo", "zhong", "hua", "ren", "min"};
        for (String k : keys) {
            List<Candidate> l = new ArrayList<Candidate>();
            d.exact(0, k, 4, 1.0f, l);
            StringBuilder sb = new StringBuilder();
            for (Candidate c : l) sb.append(c.word).append("(").append(c.weight).append(") ");
            System.out.println(k + ": " + sb);
        }
    }
}
