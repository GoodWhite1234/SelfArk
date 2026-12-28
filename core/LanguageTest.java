package selfark;

import java.time.*;
import java.util.*;
import static selfark.ArkTest.check;

public class LanguageTest {
    public static void main(String[] args) {
        String title="\u89c2\u661f\u8bfe";
        String original=title+"\u4e0a\u7ed9\u5b66\u5458\u8bb2\u661f\u56fe";
        String alias="\u661f\u56fe\u8bfe";
        String database="\u6570\u636e\u5e93";
        check(Flow.classify(original).keySet().equals(Set.of("Astronomy and space","Society and education")),"Chinese classification");
        check(Flow.classify(database).containsKey("Computing and information"),"Chinese database");
        check(Flow.classify("DATABASE").containsKey("Computing and information"),"English case");
        Instant now=Sample.time("06-01T00:00");
        Ark a=new Ark(()->now);
        String id=Flow.ingest(a,Flow.parse(original,false),null,"\u77e5\u8bc6",title,
            alias+"\uff0cNight sky",original,"",true,Set.of("\u7b79\u5907"),null);
        Ark restored=new Ark(()->now);
        restored.restore(a.backup(),false);
        check(a.read(id,now,now).equals(restored.read(id,now,now)),"unchanged archive");
        for(String q:List.of("PLANNING","Star chart class","night sky","Students",alias))
            check(restored.search(q,now,now).equals(Set.of(id)),q);
        Sample demo=new Sample();
        check(demo.db.search(alias,now,now).equals(Set.of(demo.id)),"English alias");
        check(demo.db.search("\u5317\u6781\u661f",Sample.time("03-31T00:00"),now).isEmpty(),"history");
        System.out.println("PASS English and Chinese classification, bilingual lookup, preserved values and time limits");
    }
}
