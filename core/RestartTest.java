package selfark;

import java.time.*;
import java.util.*;
import javax.crypto.spec.SecretKeySpec;
import static selfark.ArkTest.check;

/** Desktop harness. The ephemeral test key crosses only a private stdin pipe. */
public class RestartTest {
    public static void main(String[] args) throws Exception {
        byte[] bytes=System.in.readNBytes(32);
        SecretKeySpec key=new SecretKeySpec(bytes,"AES");
        Sample demo=new Sample();
        if(args[0].equals("write")) {
            demo.db.source("demo","big","0",null,"SYNTHETIC_ONLY_".repeat(11000),null);
            System.out.write(Seal.encrypt(key,demo.db.archive()));
            System.out.flush();
            return;
        }
        Ark copy=Ark.reopen(Seal.decrypt(key,System.in.readAllBytes()),()->demo.now);
        String object=copy.ids().iterator().next();
        Instant march=copy.end(YearMonth.of(2026,3),Sample.Z);
        Instant april=copy.end(YearMonth.of(2026,4),Sample.Z);
        Instant[] points={march,Sample.time("04-10T10:00"),Sample.time("04-12T08:59"),
            Sample.time("04-12T09:00"),april,april,Sample.time("05-06T11:00"),Sample.time("05-20T08:00")};
        for(int i=0;i<8;i++) {
            Instant t=points[i], k=(i==2||i==3||i==5)?demo.now:t;
            Ark.View v=copy.read(object,t,k);
            String phase=i==3||i==5||i==6?"试讲":"筹备";
            check(v.current().number()==(i==0?1:2) && v.pending().size()==(i<4?0:1) &&
                v.tags().size()==3 && v.tags().values().stream().anyMatch(tag->tag.name().equals(phase)),"restart "+i);
        }
        var v=copy.read(object,march,march);
        String report=Flow.preview(copy,object,march,march,v.current().id(),Set.copyOf(v.current().sourceRefs()),300);
        check(!report.contains("北极星") && !report.contains("改主意") && report.contains("先讲星图"),"preview");
        check(copy.originals().size()==5 && copy.search("星图课",march,march).equals(Set.of(object)),"records");
        System.out.println("PASS 手机演示样例跨 JVM 重开 T01–T08 三月分享隔离");
    }
}
