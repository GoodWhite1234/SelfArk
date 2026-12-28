#!/bin/sh
# Run from a complete local history (including the original M2 commit).
set -eu
cd "$(dirname "$0")/.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
mkdir "$out/old" "$out/new"
ref=${SELFARK_M2_REF:-234bff87b2f61c1065561ea7c305bab5507edec1}
if ! git rev-parse --verify "$ref^{commit}" >/dev/null 2>&1; then
    ref=3d88c1b2739d225f9a2bec504e301e95e234f90a
fi
git archive "$ref" core | tar xf - -C "$out/old"
cat > "$out/Old.java" <<'JAVA'
package selfark;
class Old {
    public static void main(String[] args) {
        Sample s=new Sample();
        System.out.print(s.db.archive());
    }
}
JAVA
cat > "$out/New.java" <<'JAVA'
package selfark;
class New {
    public static void main(String[] args) throws Exception {
        String raw=new String(System.in.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8);
        Sample s=new Sample();
        Ark a=new Ark(()->s.now);
        a.restore(raw,true);
        Ark b=new Ark(()->s.now);
        b.restore(a.backup(),false);
        String id=b.ids().iterator().next();
        if (!raw.contains("\u661f\u56fe") || !b.archive().contains("\u661f\u56fe") || b.search("star chart class",s.now,s.now).size()!=1 || b.originals().size()!=4 || b.read(id,s.now,s.now).current().number()!=2
            || !b.read(id,s.now,s.now).equals(a.read(id,s.now,s.now))) throw new AssertionError();
        System.out.println("PASS original M2 export -> English legacy restore -> JSON export -> empty restore");
    }
}
JAVA
java -m jdk.compiler/com.sun.tools.javac.Main -d "$out/old" "$out/old/core/"*.java "$out/Old.java"
java -m jdk.compiler/com.sun.tools.javac.Main -d "$out/new" core/*.java "$out/New.java"
java -cp "$out/old" selfark.Old | java -cp "$out/new" selfark.New
