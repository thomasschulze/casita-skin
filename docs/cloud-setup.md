# Android SDK in a cloud session

Cloud sessions start without an SDK. Fetch the platform, and the build-tools only for `tools/build.py`:

```bash
mkdir -p ~/android-sdk/platforms ~/android-sdk/build-tools && cd "$(mktemp -d)"
curl -sSfLO https://dl.google.com/android/repository/platform-35_r01.zip \
  && unzip -q platform-35_r01.zip && mv android-35 ~/android-sdk/platforms/
curl -sSfLO https://dl.google.com/android/repository/build-tools_r35_linux.zip \
  && unzip -q build-tools_r35_linux.zip && mv android-15 ~/android-sdk/build-tools/35.0.0
```

The scripts find the SDK there by themselves.
