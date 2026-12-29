"""python3 test_nil_to_option.py: what the script makes of a small program, and what it must leave alone."""
import sys; sys.argv = ['x', 'syntax.BPtr']
import nil_to_option as n
SRC = '''namespace syntax

pub struct B { t: i64 = 0 }
pub struct BPtr { h: u32 = 0 }
pub fn BPtr.is_nil(p: BPtr) -> bool { p.h == 0 }
pub fn BPtr.get(p: BPtr) -> B { B {} }
pub struct D { body: BPtr = BPtr {}, other: i64 = 0 }

fn made() -> D { D { other: 1 } }
fn chained(d: D) -> bool { !d.body.is_nil() && d.body.get().t == 1 }
fn guarded(d: D) -> i64 {
    if d.other == 0 || d.body.is_nil() || d.body.get().t == 2 { return 0 }
    d.body.get().t
}
fn unchecked(d: D) -> i64 { d.body.get().t }
fn set_again(mut d: D) -> i64 {
    if !d.body.is_nil() {
        d.body = BPtr {}
        return d.body.get().t
    }
    0
}
'''
p = n.Rewriter({'a.blood': SRC}); p.find_nil(); p.find_setters(); p.declare(); p.rounds()
out = p.texts['a.blood']
assert 'body: Option<BPtr> = .None' in out
assert 'd.body is .Some(body) && body.get().t == 1' in out
assert 'if d.other == 0 { return 0 }\n    let body = d.body ?? { return 0 }\n    if body.get().t == 2 { return 0 }\n    body.get().t' in out
assert 'fn unchecked(d: D) -> i64 { d.body.get().t }' in out
assert '!d.body.is_nil()' in out and 'd.body = .None' in out
assert sorted(w for _, w, _ in p.left.values()) == ['.get without a check', '.get without a check', 'field set again']
print('ok')
