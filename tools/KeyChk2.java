import com.shuangyin.ime.core.*;
import java.io.File; import java.util.*;
public class KeyChk2 { public static void main(String[] a) throws Exception {
 BinDict d=new BinDict(new File(a[0],"pinyin.bin"));
 for(String k: new String[]{"gonghe","gongheguo","zhidao","buzhidao","heguo"}){
  List<Candidate> l=new ArrayList<>(); d.exact(0,k,6,1.0f,l);
  StringBuilder sb=new StringBuilder(); for(Candidate c:l) sb.append(c.word).append("(").append(c.weight).append(") ");
  System.out.println(k+": "+sb); } } }
