// REJECT: class 'OfAbstractAgain' is not abstract and does not implement abstract member 'y'
// An interface below another one that makes its property abstract again counts, also after an unrelated interface.
interface Reads { val y: Int }
interface Writes { var y: Int get() = 1; set(value) {} }
interface AbstractAgain : Writes { override var y: Int }
class OfAbstractAgain : Reads, Writes, AbstractAgain
