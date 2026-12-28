package selfark;

import java.time.*;
import java.util.*;
import static selfark.Ark.*;

final class Sample {
    static final ZoneId Z = ZoneId.of("Asia/Shanghai");
    static Instant time(String s) {
        return LocalDateTime.parse("2026-" + s).atZone(Z).toInstant();
    }
    Instant now;
    final Ark db = new Ark(() -> now);
    String id, prep, trial, sky, school, pending;
    static final String TITLE = "观星课怎么上";
    String message(String provider, String req, String role, String text) {
        return db.source(provider, req, "m1", role, text, now.atZone(Z));
    }
    String write(Action action, String target, String text, String source) {
        return db.version(id, action, target, TITLE, List.of("星图课"), text, "",
            source == null ? List.of() : List.of(source), null);
    }
    Sample() {
        now = time("03-02T09:00");
        String a = message("demo-a","sky-001","user","观星课上，我准备先讲星图，再带学员找北斗七星。");
        id = db.create("知识");
        prep = db.tag("阶段","筹备",null);
        trial = db.tag("阶段","试讲",null);
        sky = db.tag("主题","天文学与宇宙",null);
        school = db.tag("主题","社会与教育",null);
        write(Action.ADOPT,null,"先讲星图，再找北斗",a);
        db.change(id,null,a,Map.of(prep,true,sky,true,school,true));
        now = time("04-10T10:00");
        String b = message("B","2","user","我改主意了，先找北斗，再用星图核对");
        write(Action.ADOPT,null,"先找北斗，再用星图核对",b);
        now = time("04-18T14:00");
        String c = message("B","3","assistant","可以加一段北极星辨认");
        pending = write(Action.PROPOSE,null,"可以加一段北极星辨认",c);
        now = time("05-06T11:00");
        Instant start = time("04-12T09:00");
        String d = db.source(null,null,null,"user","4 月 12 日上午 9 点开始试讲",start.atZone(Z));
        db.change(id,start,d,Map.of(prep,false,trial,true));
        now = time("05-20T08:00");
        db.change(id,null,null,Map.of(trial,false,prep,true));
        now = time("06-01T00:00");
    }
}
