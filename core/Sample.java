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
    static final String TITLE = "How to teach a stargazing lesson";
    String message(String provider, String req, String role, String text) {
        return db.source(provider, req, "m1", role, text, now.atZone(Z));
    }
    String write(Action action, String target, String text, String source) {
        return db.version(id, action, target, TITLE, List.of("Star chart class"), text, "",
            source == null ? List.of() : List.of(source), null);
    }
    Sample() {
        now = time("03-02T09:00");
        String a = message("demo-a","sky-001","user","In my stargazing lesson, I plan to explain the star chart first, then help students find the Big Dipper.");
        id = db.create("Knowledge");
        prep = db.tag("Stage","Planning",null);
        trial = db.tag("Stage","Trial",null);
        sky = db.tag("Topic","Astronomy and space",null);
        school = db.tag("Topic","Society and education",null);
        write(Action.ADOPT,null,"Explain the star chart first, then find the Big Dipper",a);
        db.change(id,null,a,Map.of(prep,true,sky,true,school,true));
        now = time("04-10T10:00");
        String b = message("B","2","user","I changed my mind. Find the Big Dipper first, then check the star chart.");
        write(Action.ADOPT,null,"Find the Big Dipper first, then check the star chart",b);
        now = time("04-18T14:00");
        String c = message("B","3","assistant","We could add a section on identifying Polaris");
        pending = write(Action.PROPOSE,null,"We could add a section on identifying Polaris",c);
        now = time("05-06T11:00");
        Instant start = time("04-12T09:00");
        String d = db.source(null,null,null,"user","The trial started at 9 a.m. on April 12",start.atZone(Z));
        db.change(id,start,d,Map.of(prep,false,trial,true));
        now = time("05-20T08:00");
        db.change(id,null,null,Map.of(trial,false,prep,true));
        now = time("06-01T00:00");
    }
}
