"""Compile Java 8 with javac, which reads its sources from a file: on the command line, a deep checkout passes
Windows' limit of 32767 characters."""
import os
from pathlib import Path
import subprocess
import tempfile

from android_sdk import java_tool


def argfile_text(sources):
    """{sources} as javac reads them from a file: one quoted path a line."""
    # Inside quotes javac takes a backslash as an escape, so Windows paths double theirs.
    return ''.join('"' + str(source).replace('\\', '\\\\').replace('"', '\\"') + '"\n' for source in sources)


def compile_java(sources, classes, classpath=()):
    """Compiles {sources} for Java 8 into the folder {classes}, against the jars and folders on {classpath}."""
    with tempfile.TemporaryDirectory(prefix='javac-') as folder:
        argfile = Path(folder) / 'sources.txt'
        argfile.write_text(argfile_text(sources), encoding='utf-8')
        # javac reads the file in its JVM's default charset, which is UTF-8 only from JDK 18 on.
        # Java 8 is meant, so javac need not warn that it is old.
        command = [java_tool('javac'), '-J-Dfile.encoding=UTF-8', '-encoding', 'UTF-8', '--release', '8', '-Xlint:-options']
        if classpath:
            command += ['-cp', os.pathsep.join(map(str, classpath))]
        subprocess.run([*command, '-d', str(classes), f'@{argfile}'], check=True)
