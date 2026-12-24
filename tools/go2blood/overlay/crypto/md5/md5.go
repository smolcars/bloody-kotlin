// Package md5 provides the standard digest used by Kotlin's JVM name mangling.
package md5

const Size = 16

//blood:rt.native.md5_sum
func Sum(data []byte) [Size]byte
