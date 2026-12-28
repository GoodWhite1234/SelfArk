package selfark;

import java.time.*;
import java.util.*;
import java.util.function.Consumer;
import static selfark.Ark.*;

final class Flow {
    record Message(String id,String role,String text,ZonedDateTime time) {}
    record Input(String provider,String request,List<Message> messages) {}
    static final String[] KINDS="知识 技能 经历 情感 思想与信念 价值观与偏好 身份与人格 社会关系 愿望与目标 身体与状态".split(" ");
    static final String[] TERMS={
        "哲学与宗教 哲学 宗教","数学与逻辑 代数 数学 逻辑","物理与化学 物理 化学",
        "天文学与宇宙 月相 星图 北斗 北极星 观星","地球与地理 地理 地质","生命科学 生物 细胞",
        "医学与健康 医学 健康","心理与认知 心理 认知","计算机与信息 数据库 索引 编程",
        "工程与技术 工程 技术","历史与文明 历史 文明","政治与法律 政治 法律",
        "经济与金融 经济 金融","社会与教育 学员 教育 观星课 教学","语言与艺术 诗歌 艺术 文学",
        "生活与实践 烹饪 园艺"};
    static Map<String,String> classify(String text) {
        Map<String,String> hits=new LinkedHashMap<>();
        for (String row:TERMS) {
            String[] words=row.split(" ");
            for (String word:words) if (text.contains(word)) {
                hits.put(words[0],word+" @"+text.indexOf(word)); break;
            }
        }
        return hits;
    }
    private static String required(Object value) {
        if (!(value instanceof String s) || s.isBlank()) throw new IllegalArgumentException();
        return s;
    }
    static Input parse(String raw,boolean json) {
        String body=required(raw).strip();
        if (body.length()>200000) throw new IllegalArgumentException();
        if (!json && !body.startsWith("{") && !body.startsWith("[")) {
            if (body.matches("(?i)(https?://|www\\.)\\S+")) throw new IllegalArgumentException("link");
            return new Input(null,null,List.of(new Message(null,null,raw,null)));
        }
        Map<?,?> root=(Map<?,?>)Json.parse(body);
        if (!"selfark.conversation/1".equals(root.get("schema"))) throw new IllegalArgumentException();
        List<Message> list=new ArrayList<>();
        Set<String> seen=new HashSet<>();
        for (Object o:(List<?>)root.get("messages")) {
            Map<?,?> m=(Map<?,?>)o;
            String id=required(m.get("id"));
            if (required(m.get("text")).strip().matches("(?i)(https?://|www\\.)\\S+")) throw new IllegalArgumentException("link");
            if (!seen.add(id)) throw new IllegalArgumentException();
            list.add(new Message(id,(String)m.get("role"),required(m.get("text")),
                m.get("at")==null ? null : ZonedDateTime.parse(required(m.get("at")))));
        }
        if (list.isEmpty()) throw new IllegalArgumentException();
        return new Input(required(root.get("provider")),required(root.get("request_id")),List.copyOf(list));
    }
    static List<Source> existing(Ark db,Input input) {
        List<Source> found=db.originals().stream().filter(s->input.request!=null &&
            input.request.equals(s.requestId()) && input.provider.equals(s.provider()))
            .sorted(Comparator.comparingLong(Source::seq)).toList();
        if (!found.isEmpty() && !found.stream().map(s->new Message(s.messageId(),s.speaker(),
            s.rawText(),s.occurredAt())).toList().equals(input.messages)) throw new IllegalArgumentException("conflict");
        return found;
    }
    static String ingest(Ark db,Input in,String object,String kind,String title,String aliases,
                         String text,String reason,boolean adopt,Set<String> topics,Instant effective) {
        synchronized(db) {
            required(title); required(text);
            if (!existing(db,in).isEmpty()) throw new IllegalStateException("duplicate");
            if (object!=null && !db.ids().contains(object)) throw new IllegalArgumentException();
            String id=object==null ? db.create(kind) : object;
            List<String> refs=in.messages.stream().map(m->db.source(in.provider,in.request,m.id,
                m.role,m.text,m.time)).toList();
            db.version(id,adopt ? Action.ADOPT : Action.PROPOSE,null,title,
                Arrays.stream(aliases.split("[,，]")).map(String::strip).filter(s->!s.isEmpty()).toList(),
                text,reason,refs,effective);
            Map<String,Boolean> changes=new HashMap<>();
            for (String tag:topics) changes.put(db.label("主题",tag),true);
            if (!changes.isEmpty()) db.change(id,effective,null,changes);
            return id;
        }
    }
    static String preview(Ark db,String id,Instant t,Instant k,String version,Set<String> selected,int limit) {
        View v=db.read(id,t,k);
        Version chosen=v.history().stream().filter(x->x.id().equals(version)).findFirst().orElseThrow();
        if (!chosen.sourceRefs().containsAll(selected)) throw new SecurityException();
        StringBuilder b=new StringBuilder("# ").append(chosen.title()).append("\nT ").append(t)
            .append(" · K ").append(k).append("\n已采纳 V").append(chosen.number()).append("\n").append(chosen.text());
        for (String ref:chosen.sourceRefs()) if (selected.contains(ref))
            b.append("\n来源 ").append(ref).append("\n").append(v.sources().get(ref).rawText());
        String s=b.toString();
        return s.substring(0,s.offsetByCodePoints(0,Math.min(limit,s.codePointCount(0,s.length()))));
    }
    static void send(String preview,boolean confirmed,Consumer<String> receiver) {
        if (confirmed) receiver.accept(preview);
    }
}
