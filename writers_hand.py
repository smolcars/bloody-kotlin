"""The edits by hand after writers.py."""
from pathlib import Path
def ed(f,*pairs):
    if not Path('compiler/'+f).exists(): print('NO FILE',f); return
    p=Path('compiler/'+f); s=p.read_text()
    for a,b in pairs:
        n=s.count(a)
        if n!=1: print('NOT FOUND' if n==0 else 'TWICE',f,a[:70]); continue
        s=s.replace(a,b)
    p.write_text(s)
ed('check/metrograph.blood',('        let _ = b.WriteByte(w.k)\n','        b.push("${w.k} ")\n'))
ed('check/typeuse.blood',('        let _ = b.WriteByte(48u8 + s.Kind)\n        let _ = b.WriteByte(s.Arg)\n','        b.push("${s.Kind}.${s.Arg};")\n'))
p=Path('compiler/driver/libraries.blood'); s=p.read_text()
s=s.replace('    let stamp = rt.Func.of(38, b.h)\n','').replace('gen.call_Str__bool(stamp, ','add_file_stamp(mut b, ')
i=s.index('@overflow(wrap)\npub fn libraryKey_f1('); j=s.index('\n}\n',i)+3
s=s[:i]+'''/// Adds what tells whether the file changed. It's false for a directory and for a file that can't be read.
priv fn add_file_stamp(mut key: str, path: rt.Str) -> bool needs { rt.Go } {
    let found = disk.info(path.raw()) catch { _ => return false }
    if found.is_folder() { return false }
    key.push("${display.quote(path.to_str())} ${found.size} ${found.changed}\\n")
    true
}
'''+s[j:]
p.write_text(s)
ed('driver/kotlinc_test_.blood',('keyPath_f1(p, h, item_path','keyPath_f1(p, mut h, item_path'))
import re
p=Path('compiler/gen/call.blood'); s=p.read_text()
s,n=re.subn(r'\n        38 => \{ call_Str__bool_case38\(f, a0\) \}','',s)
s,m=re.subn(r'\n(@\w+(\(\w+\))?\n)*(priv )?fn call_Str__bool_case38\(.*?(?=\n(@|priv|pub|fn|//|\n|$))','',s,flags=re.S)
print(n,m)
p.write_text(s)
Path('compiler/text/writer.blood').unlink()
