"""The launcher's Toggle buttons (PadToggle.java with android/app/src/jvmtest's PadToggleJvmTest) and their way to the host: DM_PAD_TOGGLE at the start, Native.padToggle
live. The latch itself is t_android_input.c's t_toggle. The JVM part is skipped without a JDK."""
import shutil
import subprocess
import tempfile
import unittest
from pathlib import Path

REPO = Path(__file__).resolve().parents[3]
APP = REPO / 'android/app/src/main/java/dev/nxnative/android'
TEST = REPO / 'android/app/src/jvmtest/java/dev/nxnative/android/PadToggleJvmTest.java'


class Wiring(unittest.TestCase):
    def test_start_and_live(self):
        g = (APP / 'GameActivity.java').read_text(encoding='utf-8')
        self.assertIn('env.add("DM_PAD_TOGGLE=" + padToggle)', g)
        self.assertIn('Native.padToggle(-1)', g)
        self.assertIn('static native void padToggle(int mask);', (APP / 'Native.java').read_text(encoding='utf-8'))
        shim = (REPO / 'android/app/src/main/cpp/nxlaunch.c').read_text(encoding='utf-8')
        self.assertIn('#pragma weak nxhost_input_toggle\n', shim)
        self.assertIn('if (nxhost_input_toggle) nxhost_input_toggle(mask);', shim)
        self.assertIn('{"padToggle", "(I)V", (void *)j_pad_toggle}', (REPO / 'dm/host/android/jni_android.c').read_text(encoding='utf-8'))


@unittest.skipUnless(shutil.which('javac') and shutil.which('java'), 'no JDK')
class PadToggleJvm(unittest.TestCase):
    def test_jvm(self):
        with tempfile.TemporaryDirectory() as d:
            src = [str(APP / 'PadMap.java'), str(APP / 'PadToggle.java'), str(TEST)]
            subprocess.run(['javac', '-Xlint:all', '-Werror', '-encoding', 'UTF-8', '-d', d, *src], check=True, capture_output=True, text=True)
            r = subprocess.run(['java', '-cp', d, 'dev.nxnative.android.PadToggleJvmTest'], capture_output=True, text=True)
            self.assertEqual(r.returncode, 0, r.stderr)
            self.assertEqual(r.stdout.strip(), 'ok')


if __name__ == '__main__':
    unittest.main()
