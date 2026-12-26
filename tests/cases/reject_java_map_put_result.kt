// REJECT: only safe (?.) or non-null asserted (!!.) calls
fun main() { val m = java.util.HashMap<String, String>(); m.put("a", "b").length }
