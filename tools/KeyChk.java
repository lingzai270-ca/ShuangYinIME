import com.shuangyin.ime.core.BinDict;
import com.shuangyin.ime.core.Candidate;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class KeyChk {
    public static void main(String[] a) throws Exception {
        BinDict d = new BinDict(new File(a[0], "pinyin.bin"));
        for (String k : new String[]{"dao", "he", "gong", "guo", "bu", "zhi"}) {
            List<Candidate> l = new ArrayList<Candidate>();
            d.exact(0, k, 12, 1.0f, l);
            StringBuilder sb = new StringBuilder();
            for (Candidate c : l) sb.append(c.word).append("(").append(c.weight).append(") ");
            System.out.println(k + ": " + sb);
        }
    }
}
