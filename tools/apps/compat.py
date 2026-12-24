"""Compatibility changes applied equally to every compiler's app copy."""
from pathlib import Path
import hashlib
import platform
import subprocess
import sys

MEDIA = "libraries/mediaupload/impl/src/test/assets"


def verify_media(checkout):
    def git(*args):
        return subprocess.check_output(["git", *args], cwd=checkout, text=True)

    paths = git("ls-tree", "-r", "--name-only", "HEAD", "--", MEDIA).splitlines()
    if len(paths) != 7:
        raise ValueError("Unexpected Element X media fixtures")
    for path in paths:
        pointer = git("show", f"HEAD:{path}").splitlines()
        data = (checkout / path).read_bytes()
        if (f"size {len(data)}" not in pointer or
                f"oid sha256:{hashlib.sha256(data).hexdigest()}" not in pointer):
            raise ValueError(f"Missing or incorrect Git LFS fixture {path}. Rerun checkout.py")


def prepare_camera(checkout):
    # The packaged Nitro view managers test a final class for an interface
    # it cannot implement. Test the same object through its abstract spec.
    root = checkout / ("node_modules/react-native-vision-camera/nitrogen/generated/"
                       "android/kotlin/com/margelo/nitro/camera/views")
    for view, digest in (
        ("HybridFrameRendererView", "55fb3bc70627fa3672cea93952bf6713fc2482ad3cdcc796c37b8bbfbb921ebd"),
        ("HybridPreviewView", "bd24ad3b94fc06f72e8f5097961865436b3a7520f25e385b8a6027d45ecb367b"),
    ):
        source = root / f"{view}Manager.kt"
        if source.resolve() != source or not source.is_file():
            raise ValueError("Install the locked Blixt dependencies first")
        before = b"val hybridView = holder.hybridView\n    holder.lastState = null"
        after = before.replace(b"hybridView =", f"hybridView: {view}Spec =".encode())
        current = source.read_bytes()
        original = current.replace(after, before)
        if hashlib.sha256(original).hexdigest() != digest or original.count(before) != 1:
            raise ValueError("Unexpected Blixt camera dependency")
        if original == current:
            # Avoid writing through a hard link to the package manager cache.
            temp = source.with_suffix(".kt.tmp")
            with temp.open("xb") as out:
                out.write(original.replace(before, after))
            temp.replace(source)


def prepare(app, checkout):
    def status():
        return subprocess.check_output(["git", "status", "--porcelain"], cwd=checkout, text=True)

    if app == "libretube":
        # Nonlocal returns in expression bodies need explicit types since 2.5.
        # These functions both inferred Unit on Kotlin 2.3.
        path = Path("app/src/main/java/com/github/libretube/util/PlayingQueue.kt")
        edits = {line: (b") = synchronized(", b"): Unit = synchronized(") for line in (75, 155)}
    elif app == "blixt":
        prepare_camera(checkout)
        # Bundle JS into the debug APK so it can launch without a Metro server.
        path = Path("android/app/build.gradle")
        edits = {35: (b'        "chainregtestNormalDebug",\n', b'')}
    elif app == "nia":
        path = Path("core/notifications/src/main/kotlin/com/google/samples/apps/"
                    "nowinandroid/core/notifications/SystemTrayNotifier.kt")
        edits = {62: (b") = with(context)", b"): Unit = with(context)")}
    elif app == "tasks" and sys.platform == "darwin" and platform.machine() == "arm64":
        # The app hardcodes Intel protoc. The published arm64 gRPC plugin
        # also contains an Intel executable, so use a native build of its tag.
        path = Path("wear-datalayer/build.gradle.kts")
        if not (checkout.parents[1] / "tools/protoc-gen-grpc-java").is_file():
            raise ValueError("Build the native gRPC Java 1.73.0 plugin as described in docs/APPS.md")
        edits = {
            45: (b"+ archSuffix", b'+ ":osx-aarch_64"'),
            52: (b"artifact = libs.protobuf.protoc.gen.grpc.java.get().toString()",
                 b'path = rootProject.file("../../tools/protoc-gen-grpc-java").absolutePath'),
        }
    else:
        if app == "element":
            verify_media(checkout)
        if status():
            raise ValueError("App copy has local changes")
        if app == "ha":
            # Match the pinned project's public debug setup action.
            mock = (checkout / ".github/mock-google-services.json").read_bytes()
            for module in ("app", "wear", "automotive"):
                target = checkout / module / "google-services.json"
                if not target.exists():
                    with target.open("xb") as stream:
                        stream.write(mock)
                if target.is_symlink() or target.read_bytes() != mock:
                    raise ValueError("Expected Home Assistant's checked-in mock configuration")
        return

    original = subprocess.check_output(["git", "show", f"HEAD:{path}"], cwd=checkout)
    lines = original.splitlines(keepends=True)
    for number, (before, after) in edits.items():
        line = lines[number - 1]
        if line.count(before) != 1:
            raise ValueError(f"{app} pin no longer matches the adjustment at {path}:{number}")
        lines[number - 1] = line.replace(before, after)
    revised = b"".join(lines)
    source = checkout / path
    if not status() and source.read_bytes() == original:
        source.write_bytes(revised)
    if status() != f" M {path}\n" or source.read_bytes() != revised:
        raise ValueError(f"Unexpected changes in the {app} copy")
