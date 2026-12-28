"""The edits by hand after `messages.py tests`. Run it at the root of the checkout."""
import re
from pathlib import Path
def edit(f,*pairs):
    p=Path('compiler/'+f)
    if not p.exists(): print('NO FILE',f); return
    s=p.read_text()
    for a,b in pairs:
        n=s.count(a)
        if n!=1: print('NOT FOUND' if n==0 else 'TWICE',f,a[:70]); continue
        s=s.replace(a,b)
    p.write_text(s)
def drop(s,name):
    m=re.search(r'\n(//[^\n]*\n)*(@overflow\(wrap\)\n)?pub fn '+re.escape(name)+r'\(.*?\n\}\n',s,re.S)
    if not m: print('NOT FOUND',name); return s
    return s[:m.start()]+s[m.end():]
p=Path('compiler/harness/report.blood'); s=p.read_text()
for n in('Report.Fatal','Report.Fatalf','Report.Errorf','Report.Error','Report.Logf','Report.Log','Report.Skipf','Report.Skip','Report.Helper','Test.Parallel'): s=drop(s,n)
s=s.replace('c.Fatalf(rt.text("TempDir: %v"), rt.slice_of<rt.Iface>([err]))','c.fatal("TempDir: ${text_of(err)}")')
s=s.replace('c.Errorf(rt.text("TempDir RemoveAll cleanup: %v"), rt.slice_of<rt.Iface>([err]))','c.error("TempDir RemoveAll cleanup: ${text_of(err)}")')
s=s.replace('c.Fatalf(rt.text("cannot set environment variable: %v"), rt.slice_of<rt.Iface>([err]))','c.fatal("cannot set environment variable: ${text_of(err)}")')
s=s.replace('display.format(rt.text("%03d"), rt.slice_of<rt.Iface>([rt.Iface { t: typeid.T_int, d: c.temps().to_u64() }]))','rt.Str.of(digits(c.temps(), 3))')
i=s.index('@overflow(wrap)\npub fn Report.log(')
s=s[:i]+'''/// Says what went wrong and goes on with the test.
pub fn Report.error(c: Report, message: str) needs { rt.Go } {
    c.note(message)
    c.Fail()
}

/// Says what went wrong and ends the test.
pub fn Report.fatal(c: Report, message: str) needs { rt.Go } {
    c.note(message)
    c.FailNow()
}

pub fn Report.note(c: Report, message: str) needs { rt.Go } { c.log(rt.Str.of(message)) }

/// Says why the test can't run here, and ends it.
pub fn Report.skip(c: Report, message: str) needs { rt.Go } {
    c.note(message)
    c.SkipNow()
}

'''+s[i:]
p.write_text(s)
Path('compiler/harness/words.blood').write_text('''/// How a failed test writes what it got.
namespace harness

pub fn text_of(error: rt.Iface) -> str needs { rt.Go } { if error.is_nil() { "no error" } else { gen.m_Error(error).to_str() } }

pub fn listed(texts: rt.Slice<rt.Str>) -> str needs { rt.Go } { "[${std.text.join([text.to_str() for text in texts.view()], " ")}]" }

pub fn listed_quoted(texts: rt.Slice<rt.Str>) -> str needs { rt.Go } {
    "[${std.text.join([display.quote(text.to_str()) for text in texts.view()], " ")}]"
}

pub fn problems(errors: rt.Slice<syntax.ErrorPtr>) -> str needs { rt.Go } {
    "[${std.text.join([error.Error().to_str() for error in errors.view()], " ")}]"
}

pub fn numbers(list: rt.Slice<i64>) -> str needs { rt.Go } { "[${std.text.join(["$number" for number in list.view()], " ")}]" }

pub fn short_numbers(list: rt.Slice<i32>) -> str needs { rt.Go } { "[${std.text.join(["$number" for number in list.view()], " ")}]" }

pub fn hex(bytes: rt.Slice<u8>) -> str needs { rt.Go } { std.text.join([std.text.fmt_hex_u64(byte.to_u64(), 2) for byte in bytes.view()], "") }

pub fn digest(sum: [u8; 32]) -> str { std.text.join([std.text.fmt_hex_u64(byte.to_u64(), 2) for byte in sum], "") }

/// `number` with zeros before it, up to `width` digits.
pub fn digits(number: i64, width: u64) -> str {
    let text = "$number"
    while text.len() < width { text = "0$text" }
    text
}
''')
edit('classfile/frame_test_.blood',
 ('display.format(rt.text("%d: %v %v\\n"), rt.slice_of<rt.Iface>([bridge.integer(f.pos), rt.Iface { t: typeid.T___classfile_vtype, k: 3, d: rt.Ptr.new<rt.Slice<classfile.Vtype>>(f.locals).h.to_u64() }, rt.Iface { t: typeid.T___classfile_vtype, k: 3, d: rt.Ptr.new<rt.Slice<classfile.Vtype>>(f.stack).h.to_u64() }]))','rt.Str.of("${f.pos}: ${listed_types(f.locals)} ${listed_types(f.stack)}\\n")'),
 ('/// A frame, for tests.\n','priv fn listed_types(list: rt.Slice<Vtype>) -> str needs { rt.Go } { "[${std.text.join([type.shown().to_str() for type in list.view()], " ")}]" }\n\n/// A frame, for tests.\n'))
edit('classfile/long_jump_test_.blood',('t.report().Fatalf(rt.text("%v: %.500s"), rt.slice_of<rt.Iface>([err, bridge.bytes(out)]))','t.report().fatal("${harness.text_of(err)}: ${rt.Str.from_bytes(out).to_str()}")'))
edit('codegen/constintrinsic_test_.blood',
 ('t.report().Errorf(rt.text("convertConst(%v, %v, %v) = %v, %v; want %v"), rt.slice_of<rt.Iface>([tt.x, bridge.kotlin_type(tt.xt), bridge.kotlin_type(tt.rt), got, bridge.boolean(ok), tt.want]))','t.report().error("convertConst from ${tt.xt.String().to_str()} to ${tt.rt.String().to_str()} is wrong: $ok")'))
edit('kmeta/kmeta_test_.blood',
 ('t.report().Log(rt.slice_of<rt.Iface>([bridge.text(rt.Str.of(','t.report().note('),
 ('${checked.unbound} unbound type parameters",\n    ))]))','${checked.unbound} unbound type parameters",\n    )'))
edit('inline/inline_test_.blood',
 ('t.report().Errorf(rt.text("thenBy\'s compare: %+v, field %+v, aliases %v"), rt.slice_of<rt.Iface>([bridge.text(m.Method().Name()), rt.Iface { t: typeid.T_inline_ParamPtr, d: f.h.to_u64() }, rt.Iface { t: typeid.T_map_int_int, k: 4, d: m.Aliases().h.to_u64() }]))','t.report().error("thenBy\'s compare is wrong: ${m.Method().Name().to_str()}, ${m.Aliases().len()} aliases")'))
edit('driver/driver_test_.blood',('display.line(rt.slice_of<rt.Iface>([bridge.boolean(i == 1)]))','rt.Str.of("${i == 1}\\n")'))
edit('kmeta/dump_test_.blood',
 ('''display.format(rt.text("%s: k=%d mv=%v xi=%d d2=%q\\n"), rt.slice_of<rt.Iface>([
            bridge.text(rt.Str.of(path)), bridge.integer(m.K()), boxed(typeid.T___int, m.MV()), bridge.integer(m.XI()), bridge.strings(m.D2()),
        ]))''','rt.Str.of("$path: k=${m.K()} mv=${harness.numbers(m.MV())} xi=${m.XI()} d2=${harness.listed_quoted(m.D2())}\\n")'))
g=Path('compiler/gen/method.blood'); s=g.read_text()
for n in('m_Fatalf','m_Fatal','m_Logf','m_Helper','m_Errorf'):
    if 'pub fn '+n+'(' in s: s=drop(s,n)
g.write_text(s)
p=Path('compiler/classpath/classpath_test_.blood'); s=p.read_text(); p.write_text(s.replace('t.report().Errorf(rt.text("a class without its file: %v"), rt.slice_of<rt.Iface>([unreadable]))','t.report().error("a class without its file: ${harness.text_of(unreadable)}")'))

edit('classpath/classpath_test_.blood',('priv fn class_summary(info: classfile.InfoPtr) -> rt.Iface needs','priv fn class_summary(info: classfile.InfoPtr) -> str needs'),
 ('return bridge.text(rt.text("no class"))','return "no class"'),
 ("bridge.text(rt.Str.of(\"$name : $super_name, signature '$signature', NullMarked ${info.NullMarked()}, ${info.Fields().len()} fields, ${info.Methods().len()} methods\"))","\"$name : $super_name, signature '$signature', NullMarked ${info.NullMarked()}, ${info.Fields().len()} fields, ${info.Methods().len()} methods\""))
