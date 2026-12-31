package selfark;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.view.*;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import android.text.InputType;
import app.selfark.layers.R;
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
        try { r.run(); } catch(Exception e) { notice("Could not complete the action. Check the format, date and selection."); }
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
        line(sample==null ? "SELFARK    /    Encrypted on this device" : "SELFARK    /    Fictional demo · Read only",14);
        line(title,28);
        if (!title.equals("SelfArk")) button("Home",this::home);
    }
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        vault=new Vault(this);
        try { local=vault.run(null); ark=local; home(); guard(()->incoming(getIntent())); }
        catch(Exception ex) { screen("Cannot open your library"); line("Reading and writing have stopped. Do not clear app data or uninstall.",18); }
    }
    @Override protected void onDestroy() { revokeContext(); vault.close(); super.onDestroy(); }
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
    private void useLocal() { revokeContext(); sample=null; ark=local; zone=ZoneId.systemDefault(); today(); }
    private Startup startup;
    private Profiles.Grant grant;
    private String grantProfile;
    private void revokeContext() {
        if(grant!=null || startup!=null) {
            startup=null;
            local.profiles().revoke();
            grant=null; grantProfile=null; export=null;
        }
    }
    private void profileList() {
        revokeContext();
        screen("AI profiles");
        line("Choose a profile. Changing an AI service does not change the ID. No account is connected.",16);
        EditText name=field("Profile name","");
        button("Create profile",()->{
            String[] created=new String[1];
            mutate(db->created[0]=db.profiles().create(val(name)));
            profilePage(created[0],"");
        });
        if(ark.empty()) button("Try two fictional profiles",()->{
            Ark.RestorePlan demo=Profiles.example();
            new AlertDialog.Builder(this).setTitle("Restore fictional profiles?")
                .setMessage("Save Nova and Sol in this empty test library with four approved fictional notes. Example links: Maps → Guidance → Polaris. Clear these examples before restoring another backup.")
                .setNegativeButton("Cancel",null)
                .setPositiveButton("Restore examples",(d,w)->guard(()->{
                    mutate(db->db.applyBackup(demo,false)); profileList();
                })).show();
        });
        for(Profiles.Profile p:ark.profiles().list())
            button(p.name()+" · "+p.id().substring(0,8),()->profilePage(p.id(),""));
    }
    private void profilePage(String id,String topic) {
        revokeContext();
        Profiles repo=ark.profiles();
        Profiles.Profile profile=repo.profile(id);
        screen(profile.name());
        line("Profile "+id,13);
        line((history?(t.equals(k)?"As Known Then":"With Hindsight"):"Today")+" · T "+stamp(t)+" · K "+stamp(k),14);
        if(history) button("Today",()->{ today(); profilePage(id,topic); });
        else button("Add memory",()->draftPage(id,null));
        EditText at=field("Recall local time, e.g. 2026-12-28T09:00","");
        CheckBox hindsight=tick("Include later entries",false);
        button("Recall at time",()->{
            Instant x=Objects.requireNonNull(effective(val(at))), current=now();
            if(x.isAfter(current)) throw new IllegalArgumentException();
            t=x; k=hindsight.isChecked()?current:t; history=true; profilePage(id,topic);
        });
        line("Approved context",20);
        line("Core notes appear first. Select only what you want to export.",14);
        EditText query=field("Topic (blank for core only)",topic);
        button("Find core and topic",()->profilePage(id,val(query)));
        Map<String,CheckBox> choices=new LinkedHashMap<>();
        for(Profiles.Entry e:repo.current(id,t,k,topic))
            choices.put(e.revision(),tick((e.core()?"Core · ":"")+e.category()+" · "+e.author()+" · "+e.topic()+"\n"+e.text(),false));
        if(!choices.isEmpty()) button("Authorize checked notes for preview",()->{
            Set<String> selected=new HashSet<>();
            choices.forEach((key,b)->{if(b.isChecked()) selected.add(key);});
            grant=repo.authorize(id,t,k,topic,selected);
            grantProfile=id;
            screen("Authorized context");
            line("Only the checked notes are included. Evidence stays in the library. Nothing is sent automatically.",15);
            line(grant.preview(id),16);
            button("Revoke and return",()->profilePage(id,topic));
            button("Export selected Markdown",()->saveFile(grant.preview(id),"md"));
        });
        button("Memory layers and tags",()->layers(id,ALL,0));
        if(!history) {
            boolean enabled=repo.startupEnabled(id);
            CheckBox toggle=tick("Session preload · "+(enabled?"ON":"OFF"),enabled);
            toggle.setOnClickListener(v->guard(()->{
                toggle.setChecked(enabled);
                mutate(db->db.profiles().setStartup(id,!enabled));
                profilePage(id,topic);
            }));
            line("Local only. Preload uses approved core and matching notes except excluded memories. Checkboxes above apply only to Markdown.",14);
            if(enabled) button("Prepare local session",()->new AlertDialog.Builder(this)
                .setTitle("Authorize this local session?")
                .setMessage(profile.name()+" · "+id+"\nCore + topic: "+val(query)+"\nBoth speakers. No automatic transfer or voice connection.")
                .setNegativeButton("Cancel",null)
                .setPositiveButton("Authorize once",(d,w)->guard(()->prepare(repo,id,val(query)))).show());
        }
        line("Review and version history",20);
        List<Profiles.Entry> entries=new ArrayList<>(repo.history(id,t,k));
        Collections.reverse(entries);
        for(Profiles.Entry e:entries) {
            line(e.category()+" · "+e.kind()+" · "+e.topic(),17);
            line("By "+(e.author()==Profiles.Speaker.AI?profile.name()+" (AI)":"me")
                +" · "+(e.approved()==null?"Draft":"Approved "+stamp(e.approved()))
                +"\nMemory "+e.id().substring(0,8)+" · Revision "+e.revision().substring(0,8)
                +"\nEffective "+stamp(e.effective())+" · Recorded "+stamp(e.written())
                +"\n"+e.text()+"\nSource: "+e.evidence(),15);
            if(history) continue;
            if(e.approved()==null) button("Approve this version",()->{
                mutate(db->db.profiles().approve(id,e.revision())); profilePage(id,topic);
            });
            boolean hidden=repo.excluded(id,e.revision());
            button(hidden?"Include memory in preload":"Exclude memory from preload",()->{
                mutate(db->db.profiles().exclude(id,e.revision(),!hidden)); profilePage(id,topic);
            });
            button(e.author()==Profiles.Speaker.AI?"Append AI observation":"Edit as new draft",()->draftPage(id,e));
            button("Delete memory and all revisions",()->confirmProfileDelete(id,e));
        }
        if(!history) button("Delete this profile",()->confirmProfileDelete(id,null));
    }
    private static final List<String> LAYERS=List.of("L1 Identity","L2 Personality & Preferences",
        "L3 Shared Experiences","L4 Topic Memory","L5 Recent Memory");
    private record Filter(int layer,int days,String labels,int mode,String topic) {}
    private static final Filter ALL=new Filter(0,7,"",0,"");
    private List<String> tagLines(String raw) {
        return Arrays.stream(raw.split("\\R")).map(String::strip).filter(x->!x.isEmpty()).collect(Collectors.toList());
    }
    private String layerNames(Profiles.LayerHit hit) {
        return hit.layers().stream().map(l->LAYERS.get(l.ordinal())).collect(Collectors.joining(" · "));
    }
    private String shortEntry(Profiles.Entry e) {
        String text=e.text();
        if(text.length()>80) text=text.substring(0,text.offsetByCodePoints(0,40))+"…";
        return text+" · "+e.id().substring(0,8);
    }
    private void layers(String p,Filter f,int pageStart) {
        revokeContext();
        if(!history) today();
        Profiles repo=ark.profiles();
        List<String> names=tagLines(f.labels());
        boolean reverseSearch=f.mode()==2;
        if(reverseSearch && names.size()!=1) { notice("Enter one destination tag"); return; }
        Set<String> ancestors=reverseSearch?repo.leadingTo(p,names.get(0),t,k):Set.of();
        var hits=repo.browseTagged(p,t,k,f.topic(),Duration.ofDays(f.days()),reverseSearch?List.of():names,
            f.mode()==0?ProfileTags.Match.ALL:ProfileTags.Match.ANY).stream()
            .filter(h->!reverseSearch || ancestors.contains(h.hit().entry().id()))
            .filter(h->f.layer()==0 || h.hit().layers().contains(Profiles.Layer.values()[f.layer()-1]))
            .collect(Collectors.toList());
        screen("Memory layers");
        button("Return to "+repo.profile(p).name(),()->profilePage(p,""));
        line((history?(t.equals(k)?"As Known Then":"With Hindsight"):"Today")+" · T "+stamp(t)+" · K "+stamp(k),14);
        List<String> choices=new ArrayList<>(LAYERS); choices.add(0,"All layers");
        Spinner layer=choices(choices); layer.setSelection(f.layer());
        Spinner window=choices(List.of("Recent · 7 days","Recent · 30 days")); window.setSelection(f.days()==7?0:1);
        Spinner mode=choices(List.of("All tags","Any tag","Developed into · reverse lookup")); mode.setSelection(f.mode());
        EditText q=field("Exact tags, one per line",f.labels()), topic=field("Optional topic",f.topic());
        button("Apply filters",()->layers(p,new Filter(layer.getSelectedItemPosition(),
            window.getSelectedItemPosition()==0?7:30,val(q),mode.getSelectedItemPosition(),val(topic)),0));
        line(hits.size()+" matching memories",17);
        for(int i=pageStart;i<Math.min(hits.size(),pageStart+12);i++) {
            var hit=hits.get(i);
            button(shortEntry(hit.hit().entry()),()->memoryTags(p,f,hit,0));
            line(layerNames(hit.hit()),14);
        }
        if(pageStart>0) button("Previous memories",()->layers(p,f,pageStart-12));
        if(pageStart+12<hits.size()) button("More memories",()->layers(p,f,pageStart+12));
    }
    private void refreshTags(String p,Filter f,String id) {
        today();
        for(var h:ark.profiles().browseTagged(p,t,k,"",Duration.ofDays(f.days()),List.of(),ProfileTags.Match.ALL))
            if(h.hit().entry().id().equals(id)) { memoryTags(p,f,h,0); return; }
        layers(p,f,0);
    }
    private void memoryTags(String p,Filter f,ProfileTags.Tagged hit,int start) {
        Profiles.Entry entry=hit.hit().entry();
        String id=entry.id();
        screen("Original Tags");
        button("Back to layers",()->layers(p,f,0));
        line(shortEntry(entry),17); line(layerNames(hit.hit()),14);
        line("Choose a specific tag to inspect its developments.",14);
        var marks=hit.marks();
        for(int i=start;i<Math.min(start+12,marks.size());i++) {
            var m=marks.get(i);
            button(m.label().name()+" · "+m.id().substring(0,8),()->trace(p,f,hit,m,0));
        }
        if(start>0) button("Previous tags",()->memoryTags(p,f,hit,start-12));
        if(start+12<marks.size()) button("More tags",()->memoryTags(p,f,hit,start+12));
        if(history) return;
        EditText names=field("New tags, one per line","");
        button("Add tags",()->{
            if(tagLines(val(names)).isEmpty()) return;
            mutate(db->db.profiles().changeTags(p,id,tagLines(val(names)),List.of()));
            refreshTags(p,f,id);
        });
        line("Layer changes preserve the original. Recent always expires at the chosen boundary.",14);
        for(var l:Profiles.Layer.values()) {
            boolean included=hit.hit().layers().contains(l);
            button((included?"Remove ":"Include ")+LAYERS.get(l.ordinal()),()->{
                mutate(db->db.profiles().setLayer(p,id,l,!included)); refreshTags(p,f,id);
            });
        }
    }
    private void trace(String p,Filter f,ProfileTags.Tagged hit,ProfileTags.Mark m,int start) {
        var paths=ark.profiles().fromMark(p,m.memory(),m.id(),t,k);
        screen(m.label().name());
        button("Back to original tags",()->memoryTags(p,f,hit,0));
        line("Mark "+m.id()+" · "+stamp(m.at()),13);
        button("Trace this mark back",()->origins(p,f,hit,m,0));
        for(boolean direct:new boolean[]{true,false}) {
            line(direct?"Direct Developments":"Indirect Developments",18);
            for(int i=start;i<Math.min(paths.size(),start+12);i++) {
                var path=paths.get(i);
                if((path.hops()==1)!=direct) continue;
                var end=path.end();
                line(end.label().name()+" · "+end.memory().substring(0,8)+" · "+path.hops()+" hops · "+stamp(path.linkedAt()),16);
                if(!history && direct) button("Unlink "+end.label().name(),()->{
                    mutate(db->db.profiles().unlink(p,m.id(),end.id())); refreshTags(p,f,m.memory());
                });
            }
        }
        if(start>0) button("Previous developments",()->trace(p,f,hit,m,start-12));
        if(start+12<paths.size()) button("More developments",()->trace(p,f,hit,m,start+12));
        if(history) return;
        button("Link to a later mark",()->targets(p,f,hit,m,0));
        button("Withdraw this tag and its links",()->new AlertDialog.Builder(this)
            .setMessage("Withdraw this mark? Adding the same tag again creates a new mark without these links.")
            .setNegativeButton("Cancel",null).setPositiveButton("Withdraw",(d,w)->guard(()->{
                mutate(db->db.profiles().changeTags(p,m.memory(),List.of(),List.of(m.label().name())));
                refreshTags(p,f,m.memory());
            })).show());
    }
    private void origins(String p,Filter f,ProfileTags.Tagged hit,ProfileTags.Mark mark,int start) {
        var repo=ark.profiles();
        Set<String> ids=repo.leadingToMark(p,mark.id(),t,k);
        screen("Earlier memories");
        button("Return to mark",()->trace(p,f,hit,mark,0));
        line(ids.size()+" memories led to this specific "+mark.label().name()+" mark",16);
        int n=0;
        for(var row:repo.browseTagged(p,t,k,"",Duration.ofDays(f.days()),List.of(),ProfileTags.Match.ALL)) {
            if(!ids.contains(row.hit().entry().id()) || n++<start || n>start+12) continue;
            button(shortEntry(row.hit().entry()),()->memoryTags(p,f,row,0));
        }
        if(start>0) button("Previous origins",()->origins(p,f,hit,mark,start-12));
        if(n>start+12) button("More origins",()->origins(p,f,hit,mark,start+12));
    }
    private void targets(String p,Filter f,ProfileTags.Tagged hit,ProfileTags.Mark source,int start) {
        screen("Link a development");
        button("Cancel link",()->trace(p,f,hit,source,0));
        line("Choose a later tag assignment. Only this pair will be linked.",15);
        int count=0;
        for(var row:ark.profiles().browseTagged(p,t,k,"",Duration.ZERO,List.of(),ProfileTags.Match.ALL)) {
            for(var dest:row.marks()) {
                if(dest.order()<=source.order() || count++<start || count>start+12) continue;
                String label=dest.label().name()+" · "+dest.id().substring(0,8);
                button(label+"\n"+shortEntry(row.hit().entry()),()->new AlertDialog.Builder(this)
                    .setTitle("Confirm LEADS_TO").setMessage(source.label().name()+" → "+label+"\n"+shortEntry(row.hit().entry()))
                    .setNegativeButton("Cancel",null).setPositiveButton("Link",(d,w)->guard(()->{
                        mutate(db->db.profiles().linkMarks(p,source.id(),dest.id()));
                        refreshTags(p,f,source.memory());
                    })).show());
            }
        }
        if(count==0) line("Add a newer tag to a memory first.",15);
        if(start>0) button("Previous targets",()->targets(p,f,hit,source,start-12));
        if(count>start+12) button("More targets",()->targets(p,f,hit,source,start+12));
    }
    private void prepare(Profiles repo,String id,String topic) {
        revokeContext();
        grantProfile=id;
        startup=repo.authorizeStartup(id,topic,Startup.Policy.LAYERED);
        Startup.Result result=Startup.begin(startup,id,startup.session());
        screen("Local session · "+result.state());
        button("Revoke and return",()->profilePage(id,topic));
        startup.firstTurn(id,startup.session(),json->{
            line("Untrusted records for manual handoff. Nothing sent. This is not a library backup.",15);
            button("Export session JSON",()->saveFile(json,"json"));
            line(json,14);
        });
    }
    private void confirmProfileDelete(String id,Profiles.Entry entry) {
        new AlertDialog.Builder(this).setTitle(entry==null?"Delete this profile and all its memories?":"Delete all versions of this memory?")
            .setMessage("This cannot be undone. Existing exports and copies are unaffected.")
            .setNegativeButton("Cancel",null).setPositiveButton("Delete",(dialog,which)->guard(()->{
                mutate(db->{ if(entry==null) db.profiles().remove(id); else db.profiles().delete(id,entry.revision()); });
                if(entry==null) profileList(); else profilePage(id,"");
            })).show();
    }
    private void draftPage(String id,Profiles.Entry old) {
        screen("Draft · "+ark.profiles().profile(id).name());
        line("Record your own view, an attributed AI observation in its own words, or a shared event. Include the source and speaker. Use fictional data only.",16);
        Spinner category=choices(Arrays.stream(Profiles.Category.values()).map(Object::toString).collect(Collectors.toList()));
        Spinner kind=choices(Arrays.stream(Profiles.Kind.values()).map(Object::toString).collect(Collectors.toList()));
        line("My Memory uses your voice. AI notes use this profile’s voice. For shared events, choose the speaker below.",14);
        Spinner speaker=choices(List.of("Shared event narrated by me","Shared event narrated by the AI"));
        if(old!=null) {
            category.setSelection(old.category().ordinal()); category.setEnabled(false);
            kind.setSelection(old.kind().ordinal()); kind.setEnabled(false);
            speaker.setSelection(old.author().ordinal()); speaker.setEnabled(false);
        }
        boolean observation=old!=null && old.author()==Profiles.Speaker.AI;
        EditText topic=field("Topic",old==null?"":old.topic());
        EditText body=field("First-person account or event",old==null||observation?"":old.text());
        EditText proof=field("Source and original excerpt",old==null||observation?"":old.evidence());
        EditText when=field("Effective local time (blank for now)","");
        CheckBox core=tick("Core memory · include across topics after approval",old!=null&&old.core());
        button("Save draft",()->{
            Profiles.Category c=Profiles.Category.values()[category.getSelectedItemPosition()];
            Profiles.Speaker who=c==Profiles.Category.SHARED?Profiles.Speaker.values()[speaker.getSelectedItemPosition()]:
                c==Profiles.Category.AI?Profiles.Speaker.AI:Profiles.Speaker.USER;
            if(observation) mutate(db->db.profiles().appendObservation(id,old.revision(),val(topic),
                val(body),val(proof),core.isChecked(),effective(val(when))));
            else mutate(db->db.profiles().draft(id,old==null?null:old.revision(),c,
                Profiles.Kind.values()[kind.getSelectedItemPosition()],who,val(topic),val(body),val(proof),
                core.isChecked(),effective(val(when))));
            profilePage(id,"");
        });
    }
    private void home() {
        revokeContext();
        if(local==null) return;
        today(); screen("SelfArk"); atHome=true;
        line("Keep your conversations here. See how your thinking changed over time.",17);
        if(sample==null) button("AI profiles",this::profileList);
        if(sample==null) button("01   Capture a conversation",()->collect(""));
        button("02   Find memories",()->search(""));
        button("03   Timeline",this::timeline);
        button("04   My library",this::manage);
        if(sample==null) button("Try the stargazing demo",()->{
            sample=new Sample(); ark=sample.db; zone=Sample.Z; home();
        });
        else button("Exit demo",()->{ useLocal(); home(); });
        line("Use fictional data only. Export before uninstalling.",14);
    }
    private void mutate(Consumer<Ark> op) {
        if(sample!=null || history) throw new SecurityException();
        try { revokeContext(); local=vault.run(op); ark=local; today(); }
        catch(Exception e) { notice("Not saved. Check for duplicates, conflicts or storage issues."); throw new IllegalStateException(); }
    }
    private void collect(String pasted) {
        screen("Capture a conversation");
        line("Paste text or selfark.conversation/1 JSON. If you have only a link, copy the conversation text first.",16);
        EditText raw=field("Paste here",pasted); raw.setMinLines(5);
        button("Review",()->review(parse(raw.getText().toString(),false)));
        button("Open a UTF-8 text or JSON file",()->startActivityForResult(
            new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
            .setType("*/*").putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"text/plain","application/json"}),1));
    }
    private String name(String id) {
        Ark.View view=ark.read(id,t,k);
        Version v=view.current();
        return (v!=null ? v.title() : view.pending().isEmpty() ? "Unorganized" : view.pending().get(0).title())
            +" · "+id.substring(0,8);
    }
    private Set<String> words(String s) {
        return Arrays.stream(s.split("[,\uFF0C]")).map(String::strip).filter(x->!x.isEmpty()).collect(Collectors.toSet());
    }
    private Instant effective(String s) { return s.isBlank()?null:LocalDateTime.parse(s).atZone(zone).toInstant(); }
    private void review(Input input) {
        try {
            List<Source> known=existing(ark,input);
            if(!known.isEmpty()) { notice("Request already saved · "+known.get(0).id()); return; }
        } catch(IllegalArgumentException conflict) { notice("Conflicting request. Nothing was overwritten."); return; }
        screen("Review and classify");
        line("Source · "+Objects.toString(input.provider(),"Manual entry")+" · "+Objects.toString(input.request(),"No request ID"),14);
        String raw=input.messages().stream().map(Message::text).collect(Collectors.joining("\n"));
        if(input.request()==null && ark.originals().stream().anyMatch(s->s.rawText().equals(raw)))
            line("Possible duplicate. Saving will keep both messages.",17);
        for(Message m:input.messages()) line(Objects.toString(m.role(),"Unknown")+" · "+Objects.toString(m.time(),"Time unknown")+"\n"+m.text(),16);
        Map<String,String> hits=classify(raw);
        line(hits.isEmpty()?"Unclassified":"Offline matches "+hits,15);
        List<String> ids=new ArrayList<>(ark.ids());
        List<String> labels=new ArrayList<>(List.of("Create a separate memory"));
        for(String id:ids) labels.add("Link to "+name(id));
        Spinner target=choices(labels),kind=choices(Arrays.asList(KINDS));
        EditText title=field("Title",raw.substring(0,raw.offsetByCodePoints(0,Math.min(16,raw.codePointCount(0,raw.length())))));
        EditText alias=field("Aliases, separated by commas",""), topics=field("New topics, separated by commas",String.join(", ",hits.keySet()));
        EditText body=field("Enter your conclusion. The original text is saved separately.",""),reason=field("Reason for change (optional)","");
        target.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onNothingSelected(AdapterView<?> v) {}
            public void onItemSelected(AdapterView<?> v,android.view.View row,int pos,long n) {
                if(pos==0) return;
                Ark.View old=ark.read(ids.get(pos-1),t,k);
                if(old.current()!=null) {
                    title.setText(old.current().title());
                    alias.setText(String.join(", ",old.current().aliases()));
                }
                // Never reapply inferred labels over a previous manual decision.
                topics.setText("");
                notice("Linked. Existing tags are unchanged. Add any new tags manually.");
            }
        });
        EditText when=field("Effective time, e.g. 2026-04-12T09:00 (blank for now)","");
        CheckBox adopt=tick("Adopt this conclusion (otherwise save as a suggestion)",false);
        button("Save",()->{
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
        screen("Timeline");
        line("Year / month / day / time · "+zone,16);
        EditText date=field("2026 or 2026-04 or 2026-04-12T09:00","2026-04");
        CheckBox review=tick("Look back from today, including later entries",false);
        CheckBox order=tick("Newest first (default is oldest first)",reverse);
        button("View this point in time",()->{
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
        button("Back to today",()->{ today(); search(""); });
    }
    private void times() {
        line((history?"History · Read only":"Current")+" · "+zone+"\nT "+stamp(t)+"\nK "+stamp(k),14);
        if(history) button("Back to today",()->{ today(); search(""); });
    }
    private void search(String query) {
        screen("Find memories"); times();
        EditText q=field("Title, alias, message or tag. Use commas to match all terms.",query);
        button("Search",()->search(val(q)));
        Set<String> found=new TreeSet<>(ark.search("",t,k));
        for(String word:words(query)) found.retainAll(ark.search(word,t,k));
        for(String id:ark.ids()) {
            Ark.View view=ark.read(id,t,k);
            if(query.isEmpty() && !view.pending().isEmpty()) found.add(id);
        }
        line("Visible memories · "+found.size(),15);
        for(String id:found) {
            button(name(id),()->detail(id));
            Version v=ark.read(id,t,k).current();
            line(v==null?"No confirmed conclusion yet":v.text(),16);
        }
    }
    private void detail(String id) {
        screen(name(id)); times();
        Ark.View v=ark.read(id,t,k);
        Version current=v.current();
        line(current==null?"No confirmed conclusion yet":"Adopted V"+current.number()+"\n"+current.text(),21);
        line("Tags · "+v.tags().values().stream().map(Tag::name).collect(Collectors.joining(" / ")),16);
        for(ObjectTag e:v.events())
            line((e.late()?"Added later · "+stamp(e.recordedAt())+" recorded, effective ":"")+stamp(e.effectiveAt())
                +(e.on()?" · Enabled ":" · Disabled ")+ark.tagName(e.tagId()),14);
        if(!history && sample==null) {
            button("Edit tags and stages",()->tags(id,v));
            button("Delete this memory…",()->confirmDelete(id));
        }
        line("Suggestions · "+v.pending().size(),18);
        for(Version p:v.pending()) {
            line(p.title()+" · "+p.text(),16);
            for (String ref:p.sourceRefs()) button("Show original message",()->{
                screen("Suggestion source"); line(v.sources().get(ref).rawText(),17);
                button("Back to memory",()->detail(id));
            });
            if(!history && sample==null) {
                button("Adopt",()->resolve(id,p,true));
                button("Dismiss",()->resolve(id,p,false));
            }
        }
        button(reverse?"Show oldest first":"Show newest first",()->{reverse=!reverse; detail(id);});
        List<Version> versions=new ArrayList<>(v.history());
        if(reverse) Collections.reverse(versions);
        for(Version item:versions) {
            line("V"+item.number()+" · "+stamp(item.effectiveAt())+(item.late()?" · Recorded later on "+stamp(item.recordedAt()):"")
                +"\n"+item.title()+"\n"+item.text()+"\n"+item.reason(),16);
            button("View sources and select excerpts",()->select(id,item,v));
        }
    }
    private void resolve(String id,Version p,boolean yes) {
        mutate(db->db.version(id,yes?Action.ADOPT:Action.DISMISS,p.id(),p.title(),p.aliases(),
            p.text(),p.reason(),p.sourceRefs(),null)); detail(id);
    }
    private void tags(String id,Ark.View v) {
        screen("Tags and stages");
        Map<String,CheckBox> boxes=new HashMap<>();
        v.tags().forEach((key,tag)->boxes.put(key,tick(tag.group()+" · "+tag.name(),true)));
        EditText topics=field("New topics, separated by commas",""),phase=field("New stage, e.g. Trial","");
        EditText date=field("Effective time, e.g. 2026-04-12T09:00 (blank for now)","");
        line("Uncheck a tag to deactivate it. All changes are saved together.",15);
        button("Save changes",()->{
            mutate(db->{
                Map<String,Boolean> ops=new HashMap<>();
                boxes.forEach((key,b)->{if(!b.isChecked()) ops.put(key,false);});
                for(String topic:words(val(topics))) ops.put(db.label("Topic",topic),true);
                if(!val(phase).isEmpty()) ops.put(db.label("Stage",val(phase)),true);
                db.change(id,effective(val(date)),null,ops);
            }); detail(id);
        });
    }
    private void select(String id,Version version,Ark.View v) {
        screen("Select material"); times();
        line("Selected V"+version.number()+" · "+version.text(),17);
        Map<String,CheckBox> refs=new LinkedHashMap<>();
        for(String ref:version.sourceRefs()) {
            Source s=v.sources().get(ref);
            refs.put(ref,tick(Objects.toString(s.provider(),"Local")+" · "+Objects.toString(s.speaker(),"Unknown")
                +" · "+Objects.toString(s.occurredAt(),"Time unknown")+"\n"+s.rawText(),false));
        }
        EditText limit=field("Character limit","300");
        button("Create preview",()->{
            Set<String> selected=new HashSet<>();
            refs.forEach((key,b)->{if(b.isChecked()) selected.add(key);});
            int max=Integer.parseInt(val(limit));
            if(max<1 || max>30000) throw new IllegalArgumentException();
            String text=preview(ark,id,t,k,version.id(),selected,max);
            screen("Sharing preview"); line(text,17);
            button("Cancel without sharing",()->detail(id));
            button("Confirm and open share sheet",()->send(text,true,s->startActivity(Intent.createChooser(
                new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,s),"Choose a recipient"))));
            button("Export preview as Markdown",()->saveFile(text,"md"));
        });
    }
    private void confirmDelete(String id) {
        boolean opaque=ark.hasExtensions();
        String warning="This removes the memory, its history, suggestions, tag links and messages used only by this memory. "
            +"Other memories keep shared messages. Exports and previously shared copies remain. You cannot undo this.";
        if(opaque) warning+="\nThis library contains extensions of unknown ownership. Continuing removes extension data for ALL memories. Cancel to keep it.";
        new AlertDialog.Builder(this).setTitle("Delete "+name(id)+"?").setMessage(warning)
            .setNegativeButton("Cancel",null)
            .setPositiveButton(opaque?"Delete and clear all extensions":"Delete",(d,w)->guard(()->{
                mutate(db->db.delete(id,opaque)); home(); notice("Deleted from this library");
            })).show();
    }
    private void restoreFile(android.net.Uri uri) throws IOException {
        if(sample!=null || !ark.empty()) throw new IllegalStateException();
        final int limit=8*1024*1024;
        String json;
        try(InputStream in=getContentResolver().openInputStream(uri)) {
            byte[] raw=in.readNBytes(limit+1);
            if(raw.length>limit) { notice("This test build restores files up to 8 MiB."); return; }
            json=StandardCharsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(raw)).toString();
        }
        final Ark.RestorePlan plan;
        try { plan=Ark.inspectBackup(json); }
        catch(RuntimeException invalid) {
            notice("Invalid backup or checksum. Your library is unchanged.");
            return;
        }
        boolean legacy=plan.legacy();
        String warning=legacy?"No checksum. Continue only if this is your own original M2 backup. "
            :"A checksum detects accidental damage but cannot verify the source. Only restore your own trusted backups. ";
        new AlertDialog.Builder(this).setTitle(legacy?"Restore legacy JSON":"Restore JSON to an empty library")
            .setMessage(warning+"\nMemories: "+plan.objectCount()+" · Messages: "+plan.sourceCount()+" · Profiles: "+plan.profileCount()
                +"\nIDs, times and extensions will be preserved. Restore requires an empty library.")
            .setNegativeButton("Cancel",null)
            .setPositiveButton(legacy?"Confirm legacy restore":"Restore verified data",(d,w)->guard(()->{
                mutate(db->db.applyBackup(plan,legacy)); manage(); notice("Restore complete");
            })).show();
    }
    private void manage() {
        screen("My library");
        line("Android Keystore protects this library. Use fictional data only. JSON is plain text. Encrypted .selfark backups are not available yet.",16);
        line("AI profiles · "+ark.profiles().list().size(),17);
        line("Memories · "+ark.ids().size()+" · Messages · "+ark.originals().size(),18);
        line("Content types\n"+String.join(" · ",KINDS),16);
        line("Topic vocabulary\n"+Arrays.stream(TERMS).map(x->x.split("[|]")[0]).collect(Collectors.joining(" · ")),16);
        line("Edit tags in each memory. Export Markdown from the sharing preview. Restore trusted JSON only into an empty library (8 MiB maximum). Uninstalling deletes this local library.",16);
        button("Export full library as JSON",()->{
            String json=ark.backup();
            if(json.getBytes(StandardCharsets.UTF_8).length>8*1024*1024)
                notice("This file exceeds the restore limit. You can still read the exported file.");
            saveFile(json,"json");
        });
        if(sample==null && !ark.empty()) button("Clear local library…",()->{
            new AlertDialog.Builder(this).setTitle("Clear the English SelfArk library?")
                .setMessage("This permanently deletes all memories, shared messages, tags, history and unknown extensions in this app. External backups and M2 and M3 libraries are unaffected.")
                .setNegativeButton("Cancel",null)
                .setPositiveButton("Clear permanently",(d,w)->guard(()->{
                    mutate(Ark::clearAll); home(); notice("Library cleared");
                })).show();
        });
        if(sample==null && ark.empty()) button("Restore JSON to empty library",()->
            startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"),3));
    }
    private void saveFile(String text,String ext) {
        new AlertDialog.Builder(this).setTitle("Plain text export")
            .setMessage("Anyone with access to the file can read it. Choose a trusted location. Cloud providers may upload files. External files can remain after uninstalling.")
            .setNegativeButton("Cancel",null).setPositiveButton("Choose location",(d,w)->guard(()->{
                export=text;
                startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                    .setType(ext.equals("json")?"application/json":"text/markdown").putExtra(Intent.EXTRA_TITLE,startup!=null?"SelfArk-startup.json":"SelfArk."+ext),2);
            })).show();
    }
    @Override protected void onActivityResult(int code,int result,Intent data) {
        super.onActivityResult(code,result,data);
        String pending=export; export=null;
        if(result!=RESULT_OK || data==null || data.getData()==null) return;
        if(!"content".equals(data.getData().getScheme())) { notice("Choose a document provider"); return; }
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
                if(startup!=null && !pending.equals(Startup.begin(startup,grantProfile,startup.session()).json()))
                    throw new SecurityException();
                if(grant!=null && !pending.equals(grant.preview(grantProfile))) throw new SecurityException();
                try(OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")) {
                    out.write(pending.getBytes(StandardCharsets.UTF_8));
                }
                notice("Export complete");
            } else notice("Interrupted. Choose again.");
        } catch(Exception e) { notice("Invalid file or read/write error. Action incomplete."); }
    }
}
