package selfark;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.view.*;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import android.text.InputType;
import app.selfark.m3.R;
import java.time.*;
import java.util.*;
import java.util.function.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;
import static selfark.Ark.*;
import static selfark.Flow.*;

public final class Main extends Activity {
    private Vault vault;
    private Ark ark, local;
    private Sample sample;
    private LinearLayout page;
    private Instant t,k;
    private boolean history,reverse;
    private String export;
    private ZoneId zone=ZoneId.systemDefault();
    private static final int INK=0xff163d39, TEAL=0xff106b60;
    private int dp(int n) { return Math.round(n*getResources().getDisplayMetrics().density); }
    private void notice(String s) { Toast.makeText(this,s,Toast.LENGTH_LONG).show(); }
    private void guard(Runnable r) {
        try { r.run(); } catch(Exception e) { notice("操作未完成，请检查格式、日期和所选内容"); }
    }
    private <V extends android.view.View> V add(V v) {
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);
        p.bottomMargin=dp(8);
        page.addView(v,p);
        return v;
    }
    private TextView line(String s,int size) {
        TextView v=add(new TextView(this));
        v.setText(s); v.setTextSize(size); v.setTextColor(INK); v.setLineSpacing(dp(3),1);
        return v;
    }
    private Button button(String title,Runnable r) {
        Button b=add(new Button(this));
        b.setText(title); b.setAllCaps(false); b.setTextColor(0xffffffff);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(TEAL));
        b.setOnClickListener(v->guard(r));
        return b;
    }
    private EditText field(String hint,String value) {
        EditText e=add(new EditText(this));
        e.setHint(hint); e.setText(value); e.setSaveEnabled(false);
        e.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE|InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        e.setImeOptions(EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        return e;
    }
    private String val(EditText e) { return e.getText().toString().strip(); }
    private CheckBox tick(String text,boolean state) {
        CheckBox c=add(new CheckBox(this)); c.setText(text); c.setChecked(state); return c;
    }
    private Spinner choices(List<String> values) {
        Spinner sp=add(new Spinner(this));
        sp.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,values));
        sp.setMinimumHeight(dp(48));
        return sp;
    }
    private void screen(String title) {
        atHome=false;
        setContentView(R.layout.home);
        page=findViewById(R.id.column);
        page.getRootView().setOnApplyWindowInsetsListener((v,i)->{
            var bars=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
            v.setPadding(bars.left,bars.top,bars.right,bars.bottom); return i;
        });
        line(sample==null ? "SELFARK    /    本机加密仓库" : "SELFARK    /    虚构演示 · 只读",14);
        line(title,28);
        if (!title.equals("自我方舟")) button("返回首页",this::home);
    }
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        vault=new Vault(this);
        try { local=vault.run(null); ark=local; home(); guard(()->incoming(getIntent())); }
        catch(Exception ex) { screen("仓库无法打开"); line("已停止读写。请勿清除数据或卸载。",18); }
    }
    @Override protected void onDestroy() { vault.close(); super.onDestroy(); }
    @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); guard(()->incoming(i)); }
    private void incoming(Intent intent) {
        if(local!=null && Intent.ACTION_SEND.equals(intent.getAction())) {
            String s=intent.getStringExtra(Intent.EXTRA_TEXT);
            if(s!=null) { useLocal(); collect(s); }
        }
    }
    @Override public void onBackPressed() {
        if(local==null || atHome) finish(); else home();
    }
    private boolean atHome;
    private Instant now() { return sample==null ? Instant.now() : sample.now; }
    private void today() { t=k=now(); history=false; }
    private void useLocal() { sample=null; ark=local; zone=ZoneId.systemDefault(); today(); }
    private void home() {
        if(local==null) return;
        today(); screen("自我方舟"); atHome=true;
        line("把对话留在这里，沿时间找回自己的想法。",17);
        if(sample==null) button("01   收录对话",()->collect(""));
        button("02   查找记忆",()->search(""));
        button("03   时间轴",this::timeline);
        button("04   我的仓库",this::manage);
        if(sample==null) button("体验观星课 · 独立虚构样例",()->{
            sample=new Sample(); ark=sample.db; zone=Sample.Z; home();
        });
        else button("退出演示",()->{ useLocal(); home(); });
        line("测试版仅使用虚构数据。卸载前请先导出。",14);
    }
    private void mutate(Consumer<Ark> op) {
        if(sample!=null || history) throw new SecurityException();
        try { local=vault.run(op); ark=local; today(); }
        catch(Exception e) { notice("未保存。请检查重复、冲突或存储状态。"); throw new IllegalStateException(); }
    }
    private void collect(String pasted) {
        screen("收录对话");
        line("粘贴正文或 selfark.conversation/1。仅有链接时请补入正文。",16);
        EditText raw=field("在此粘贴",pasted); raw.setMinLines(5);
        button("核对内容",()->review(parse(raw.getText().toString(),false)));
        button("选择 UTF-8 文本或 JSON 文件",()->startActivityForResult(
            new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
            .setType("*/*").putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"text/plain","application/json"}),1));
    }
    private String name(String id) {
        Ark.View view=ark.read(id,t,k);
        Version v=view.current();
        return (v!=null ? v.title() : view.pending().isEmpty() ? "待整理" : view.pending().get(0).title())
            +" · "+id.substring(0,8);
    }
    private Set<String> words(String s) {
        return Arrays.stream(s.split("[,，]")).map(String::strip).filter(x->!x.isEmpty()).collect(Collectors.toSet());
    }
    private Instant effective(String s) { return s.isBlank()?null:LocalDateTime.parse(s).atZone(zone).toInstant(); }
    private void review(Input input) {
        try {
            List<Source> known=existing(ark,input);
            if(!known.isEmpty()) { notice("同一请求已收录 · "+known.get(0).id()); return; }
        } catch(IllegalArgumentException conflict) { notice("同一请求内容冲突，未覆盖"); return; }
        screen("核对与分类");
        line("来源 · "+Objects.toString(input.provider(),"手动文本")+" · "+Objects.toString(input.request(),"无请求编号"),14);
        String raw=input.messages().stream().map(Message::text).collect(Collectors.joining("\n"));
        if(input.request()==null && ark.originals().stream().anyMatch(s->s.rawText().equals(raw)))
            line("可能重复，确认保存将保留两次发言。",17);
        for(Message m:input.messages()) line(Objects.toString(m.role(),"未知")+" · "+Objects.toString(m.time(),"时间未知")+"\n"+m.text(),16);
        Map<String,String> hits=classify(raw);
        line(hits.isEmpty()?"待分类":"离线命中 "+hits,15);
        List<String> ids=new ArrayList<>(ark.ids());
        List<String> labels=new ArrayList<>(List.of("新建独立对象"));
        for(String id:ids) labels.add("关联 "+name(id));
        Spinner target=choices(labels),kind=choices(Arrays.asList(KINDS));
        EditText title=field("标题",raw.substring(0,raw.offsetByCodePoints(0,Math.min(16,raw.codePointCount(0,raw.length())))));
        EditText alias=field("别名，逗号分隔",""), topics=field("新增主题，逗号分隔",String.join("，",hits.keySet()));
        EditText body=field("手动填写观点，原话另存",""),reason=field("修改理由（可空）","");
        target.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onNothingSelected(AdapterView<?> v) {}
            public void onItemSelected(AdapterView<?> v,android.view.View row,int pos,long n) {
                if(pos==0) return;
                Ark.View old=ark.read(ids.get(pos-1),t,k);
                if(old.current()!=null) {
                    title.setText(old.current().title());
                    alias.setText(String.join("，",old.current().aliases()));
                }
                // Never reapply inferred labels over a previous manual decision.
                topics.setText("");
                notice("已关联，原标签保留。如需新增请手动填写。");
            }
        });
        EditText when=field("生效时间，留空为现在，如 2026-04-12T09:00","");
        CheckBox adopt=tick("我明确采纳此观点（默认仅存候选）",false);
        button("确认保存",()->{
            int index=target.getSelectedItemPosition();
            String[] result=new String[1];
            mutate(db->result[0]=ingest(db,input,index==0?null:ids.get(index-1),
                kind.getSelectedItem().toString(),val(title),val(alias),val(body),val(reason),
                adopt.isChecked(),words(val(topics)),effective(val(when))));
            detail(result[0]);
        });
    }
    private String stamp(Instant x) { return x.atZone(zone).toLocalDateTime().toString(); }
    private void timeline() {
        screen("时间轴");
        line("年 / 月 / 日 / 时刻 · "+zone,16);
        EditText date=field("2026 或 2026-04 或 2026-04-12T09:00","2026-04");
        CheckBox review=tick("今天回看 · 计入后来补录",false);
        CheckBox order=tick("倒序追溯（默认正序成长）",reverse);
        button("查看所选时点",()->{
            String d=val(date);
            Instant x=switch(d.length()) {
                case 4 -> ark.end(Year.parse(d),zone);
                case 7 -> ark.end(YearMonth.parse(d),zone);
                case 10 -> ark.end(LocalDate.parse(d),zone);
                default -> effective(d);
            };
            Instant current=now();
            t=x.isAfter(current)?current:x; k=review.isChecked()?current:t;
            history=true; reverse=order.isChecked(); search("");
        });
        button("回到今天",()->{ today(); search(""); });
    }
    private void times() {
        line((history?"历史只读":"当前")+" · "+zone+"\nT "+stamp(t)+"\nK "+stamp(k),14);
        if(history) button("回到今天",()->{ today(); search(""); });
    }
    private void search(String query) {
        screen("查找记忆"); times();
        EditText q=field("标题、别名、原话或标签，逗号取交集",query);
        button("查找",()->search(val(q)));
        Set<String> found=new TreeSet<>(ark.search("",t,k));
        for(String word:words(query)) found.retainAll(ark.search(word,t,k));
        for(String id:ark.ids()) {
            Ark.View view=ark.read(id,t,k);
            if(query.isEmpty() && !view.pending().isEmpty()) found.add(id);
        }
        line("可见对象 "+found.size(),15);
        for(String id:found) {
            button(name(id),()->detail(id));
            Version v=ark.read(id,t,k).current();
            line(v==null?"尚无已确认结论":v.text(),16);
        }
    }
    private void detail(String id) {
        screen(name(id)); times();
        Ark.View v=ark.read(id,t,k);
        Version current=v.current();
        line(current==null?"尚无已确认结论":"已采纳 V"+current.number()+"\n"+current.text(),21);
        line("标签 · "+v.tags().values().stream().map(Tag::name).collect(Collectors.joining(" / ")),16);
        for(ObjectTag e:v.events())
            line((e.late()?"补录 · "+stamp(e.recordedAt())+" 写入，":"")+stamp(e.effectiveAt())
                +(e.on()?" 启用 ":" 停用 ")+ark.tagName(e.tagId()),14);
        if(!history && sample==null) {
            button("更正标签与阶段",()->tags(id,v));
            button("删除此对象…",()->confirmDelete(id));
        }
        line("候选 · "+v.pending().size(),18);
        for(Version p:v.pending()) {
            line(p.title()+" · "+p.text(),16);
            for (String ref:p.sourceRefs()) button("查看候选原句",()->{
                screen("候选来源"); line(v.sources().get(ref).rawText(),17);
                button("返回对象",()->detail(id));
            });
            if(!history && sample==null) {
                button("明确采纳",()->resolve(id,p,true));
                button("关闭候选",()->resolve(id,p,false));
            }
        }
        button(reverse?"切为正序成长":"切为倒序追溯",()->{reverse=!reverse; detail(id);});
        List<Version> versions=new ArrayList<>(v.history());
        if(reverse) Collections.reverse(versions);
        for(Version item:versions) {
            line("V"+item.number()+" · "+stamp(item.effectiveAt())+(item.late()?" · 补录于 "+stamp(item.recordedAt()):"")
                +"\n"+item.title()+"\n"+item.text()+"\n"+item.reason(),16);
            button("展开原话与选段",()->select(id,item,v));
        }
    }
    private void resolve(String id,Version p,boolean yes) {
        mutate(db->db.version(id,yes?Action.ADOPT:Action.DISMISS,p.id(),p.title(),p.aliases(),
            p.text(),p.reason(),p.sourceRefs(),null)); detail(id);
    }
    private void tags(String id,Ark.View v) {
        screen("标签与阶段");
        Map<String,CheckBox> boxes=new HashMap<>();
        v.tags().forEach((key,tag)->boxes.put(key,tick(tag.group()+" · "+tag.name(),true)));
        EditText topics=field("新增主题，逗号分隔",""),phase=field("新增阶段，如试讲","");
        EditText date=field("生效时刻，如 2026-04-12T09:00，空为现在","");
        line("取消勾选即停用，所有变动一起保存。",15);
        button("保存变动",()->{
            mutate(db->{
                Map<String,Boolean> ops=new HashMap<>();
                boxes.forEach((key,b)->{if(!b.isChecked()) ops.put(key,false);});
                for(String topic:words(val(topics))) ops.put(db.label("主题",topic),true);
                if(!val(phase).isEmpty()) ops.put(db.label("阶段",val(phase)),true);
                db.change(id,effective(val(date)),null,ops);
            }); detail(id);
        });
    }
    private void select(String id,Version version,Ark.View v) {
        screen("选择材料"); times();
        line("已选 V"+version.number()+" · "+version.text(),17);
        Map<String,CheckBox> refs=new LinkedHashMap<>();
        for(String ref:version.sourceRefs()) {
            Source s=v.sources().get(ref);
            refs.put(ref,tick(Objects.toString(s.provider(),"本地")+" · "+Objects.toString(s.speaker(),"未知")
                +" · "+Objects.toString(s.occurredAt(),"时间未知")+"\n"+s.rawText(),false));
        }
        EditText limit=field("字数上限","300");
        button("生成预览",()->{
            Set<String> selected=new HashSet<>();
            refs.forEach((key,b)->{if(b.isChecked()) selected.add(key);});
            int max=Integer.parseInt(val(limit));
            if(max<1 || max>30000) throw new IllegalArgumentException();
            String text=preview(ark,id,t,k,version.id(),selected,max);
            screen("分享预览"); line(text,17);
            button("取消 · 不发送",()->detail(id));
            button("确认交给系统分享",()->send(text,true,s->startActivity(Intent.createChooser(
                new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,s),"选择接收方"))));
            button("导出所见 Markdown",()->saveFile(text,"md"));
        });
    }
    private void confirmDelete(String id) {
        boolean opaque=ark.hasExtensions();
        String warning="将移除此对象、所有历史版本、候选、标签关联及仅此对象使用的原话。"
            +"共享原话由其他对象保留。已导出的文件和已分享内容不会被删除。此操作无法撤销。";
        if(opaque) warning+="\n仓库含未知扩展，无法判断归属。继续将清除全部对象的扩展数据。如需保留，请取消。";
        new AlertDialog.Builder(this).setTitle("删除 "+name(id)+"？").setMessage(warning)
            .setNegativeButton("取消",null)
            .setPositiveButton(opaque?"删除并清空全部扩展":"确认删除",(d,w)->guard(()->{
                mutate(db->db.delete(id,opaque)); home(); notice("已从当前仓库删除");
            })).show();
    }
    private void restoreFile(android.net.Uri uri) throws IOException {
        if(sample!=null || !ark.empty()) throw new IllegalStateException();
        final int limit=8*1024*1024;
        String json;
        try(InputStream in=getContentResolver().openInputStream(uri)) {
            byte[] raw=in.readNBytes(limit+1);
            if(raw.length>limit) { notice("测试版仅恢复不超过 8 MiB 的文件"); return; }
            json=StandardCharsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(raw)).toString();
        }
        boolean legacy=!((Map<?,?>)Json.parse(json)).containsKey("sha256");
        String warning=legacy?"缺少校验值。仅当你确认这是自己的 M2 原始备份时才继续。"
            :"校验值只能检测意外损坏，不能验证来源。请仅恢复自己的可信备份。";
        new AlertDialog.Builder(this).setTitle(legacy?"兼容恢复旧版 JSON":"恢复 JSON 至空库")
            .setMessage(warning+"将保留原有 ID、时间及未知扩展，验证失败不写入。")
            .setNegativeButton("取消",null)
            .setPositiveButton(legacy?"确认是旧版并恢复":"校验并恢复",(d,w)->guard(()->{
                mutate(db->db.restore(json,legacy)); manage(); notice("恢复完成");
            })).show();
    }
    private void manage() {
        screen("我的仓库");
        line("机内仓库由 Android Keystore 保护。请勿输入真实隐私。当前 JSON 为明文，.selfark 加密备份尚未开放。",16);
        line("对象 "+ark.ids().size()+" · 原话 "+ark.originals().size()+" 条",18);
        line("内容类型\n"+String.join(" · ",KINDS),16);
        line("主题词表\n"+Arrays.stream(TERMS).map(x->x.split(" ")[0]).collect(Collectors.joining(" · ")),16);
        line("在对象页更正标签。Markdown 在选段预览中导出。仅空库可恢复可信 JSON（最大 8 MiB）。卸载会清除本机仓库。",16);
        button("导出全部 JSON",()->{
            String json=ark.backup();
            if(json.getBytes(StandardCharsets.UTF_8).length>8*1024*1024)
                notice("超过此测试版的恢复上限，导出文件仍可自行读取");
            saveFile(json,"json");
        });
        if(sample==null && !ark.empty()) button("清空本机仓库…",()->{
            new AlertDialog.Builder(this).setTitle("清空自我方舟 M3？")
                .setMessage("所有对象、共享原话、标签、历史和未知扩展都会删除。无法撤销。已另存的备份与 M2 仓库不受影响。")
                .setNegativeButton("取消",null)
                .setPositiveButton("永久清空 M3",(d,w)->guard(()->{
                    mutate(Ark::clearAll); home(); notice("M3 仓库已清空");
                })).show();
        });
        if(sample==null && ark.empty()) button("从 JSON 恢复至空库",()->
            startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"),3));
    }
    private void saveFile(String text,String ext) {
        new AlertDialog.Builder(this).setTitle("明文导出")
            .setMessage("文件可被他人读取。请自行选择可信位置，云端位置可能上传。卸载后外部文件仍可能保留。")
            .setNegativeButton("取消",null).setPositiveButton("选择位置",(d,w)->guard(()->{
                export=text;
                startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                    .setType(ext.equals("json")?"application/json":"text/markdown").putExtra(Intent.EXTRA_TITLE,"SelfArk."+ext),2);
            })).show();
    }
    @Override protected void onActivityResult(int code,int result,Intent data) {
        super.onActivityResult(code,result,data);
        String pending=export; export=null;
        if(result!=RESULT_OK || data==null || data.getData()==null) return;
        if(!"content".equals(data.getData().getScheme())) { notice("请选择文档提供者"); return; }
        try {
            if(code==3) {
                restoreFile(data.getData());
            } else if(code==1) {
                try(InputStream in=getContentResolver().openInputStream(data.getData())) {
                    byte[] bytes=in.readNBytes(800001);
                    if(bytes.length>800000) throw new IOException();
                    String text=StandardCharsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(bytes)).toString();
                    review(parse(text,"application/json".equals(getContentResolver().getType(data.getData()))));
                }
            } else if(code==2 && pending!=null) {
                try(OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")) {
                    out.write(pending.getBytes(StandardCharsets.UTF_8));
                }
                notice("已导出");
            } else notice("操作已中断，请重新选择");
        } catch(Exception e) { notice("文件无效或无法读写，未完成操作"); }
    }
}
