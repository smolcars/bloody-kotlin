// Package debug replaces Go's. There is no garbage collector to steer.
package debug

import (
	"os"
	"time"
)

func SetGCPercent(percent int) int { return 100 }

func SetMemoryLimit(limit int64) int64 { return 1<<63 - 1 }

func SetMaxStack(bytes int) int { return bytes }

func SetMaxThreads(threads int) int { return threads }

func SetPanicOnFault(enabled bool) bool { return false }

func SetTraceback(level string) {}

func FreeOSMemory() {}

//blood:rt.stack_bytes
func Stack() []byte

func PrintStack() { os.Stderr.Write(Stack()) }

type GCStats struct {
	LastGC         time.Time
	NumGC          int64
	PauseTotal     time.Duration
	Pause          []time.Duration
	PauseEnd       []time.Time
	PauseQuantiles []time.Duration
}

func ReadGCStats(stats *GCStats) {}

type BuildInfo struct {
	GoVersion string
	Path      string
	Main      Module
	Deps      []*Module
	Settings  []BuildSetting
}

type Module struct {
	Path, Version, Sum string
	Replace            *Module
}

type BuildSetting struct{ Key, Value string }

func ReadBuildInfo() (info *BuildInfo, ok bool) { return nil, false }
