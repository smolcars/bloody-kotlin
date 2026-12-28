"""Builds texts in a `str` instead of a text.Writer. Run it at the root of a checkout, as often as needed."""
import re,subprocess,sys
from pathlib import Path
sys.path.insert(0,str(Path(__file__).parent))
from messages import close,plain,literal,start_of
# These hold texts of constants, which can have half a surrogate pair that no str can hold.
BYTES={('compiler/codegen/concat.blood','recipe'),('compiler/codegen/constintrinsic.blood','b'),('compiler/check/metroannot.blood','b'),
 # Paths and sources, which can have any bytes.
 ('compiler/driver/libraries.blood','key'),('compiler/psi/psi_test_.blood','text')}
odd=[]
def byte(x):
    n=int(x) if x.isdigit() else ord(x[1]) if re.fullmatch(r"'.'",x) else None
    if n is None: return None
    return {10:'\\n',34:'\\"',92:'\\\\',36:'$$'}.get(n) or (chr(n) if 32<=n<127 else '\\u{%x}'%n)
def function(f,s):
    names=set(re.findall(r'let (\w+) = text\.Writer\.create\(\)',s)); params=set(re.findall(r'\b(\w+): text\.Writer\b',s))
    for x in names|params:
        raw=(f,x) in BYTES
        s=s.replace(f'let {x} = text.Writer.create()',f'let {x}: Vec<u8> = []' if raw else f'let {x} = ""')
        s=re.sub(rf'\b{x}: text\.Writer\b',f'mut {x}: Vec<u8>' if raw else f'mut {x}: str',s)
        at=0
        while m:=re.compile(rf'let _ = {x}\.Write(String|Byte|Rune)\(').search(s,at):
            e=close(s,m.end()); a=s[m.end():e].strip()
            if m[1]=='Byte': new=f'{x}.push("{byte(a)}")' if byte(a) and not raw else f'{x}.push({a})' if raw else None
            elif m[1]=='Rune': new=f'{x}.push_bytes(rt.Str.from_rune({a}).raw())' if raw else f'{x}.push(rt.Str.from_rune({a}).to_str())'
            else: new=f'{x}.push_bytes({a}.raw())' if raw else f'{x}.push({plain(a)})'
            if new is None: odd.append((f,s[m.start():e+1])); at=e; continue
            s=s[:m.start()]+new+s[e+1:]; at=m.start()
        s=s.replace(f'${{{x}.String().to_str()}}',f'${{{x}}}').replace(f'{x}.String().to_str()',x)
        s=re.sub(rf'\b{x}\.String\(\)',f'rt.Str.copy_bytes({x})' if raw else f'rt.Str.of({x})',s)
        s=re.sub(rf'\b{x}\.Len\(\)',f'{x}.len().to_i64()',s)
        # Every function that writes gets it to change.
        s=re.sub(rf'(\b(?:write_\w+|add_\w+|put\w*|typeKey|keyPath)\()({x})(?=, )',rf'\1mut \2',s)
    return s
if __name__=='__main__':
    for f in subprocess.check_output(['git','grep','-l','text.Writer','--','compiler'],text=True).split():
        if f.startswith('compiler/text/') or f=='compiler/gen/text.blood': continue
        p=Path(f); s=p.read_text()
        t=re.sub(r'(?m)^(?:pub |priv )?fn [^\n]*\{\n(?:.*\n)*?\}\n',lambda m:function(f,m[0]) if 'text.Writer' in m[0] else m[0],s)
        p.write_text(t)
    for x in odd: print(*x)
