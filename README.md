# Sherpa-ONNX On-Device TTS & Voice Cloning (Android)

This project implements a high-performance, offline-first Text-to-Speech system with Instant Zero-Shot Voice Cloning for native Android.

## Architecture Highlights
- **Engine**: Sherpa-ONNX (using VITS/ZipVoice architecture).
- **Runtime**: ONNX Runtime with NNAPI support for hardware acceleration.
- **Voice Cloning**: Zero-shot enrollment targeting a 512-dimension speaker embedding.
- **Audio Stack**: Low-latency `AudioTrack` API using `PCM_FLOAT` encoding.

## Performance Tuning for Android
As a Senior Systems Architect, I recommend the following optimizations for production:

1. **NNAPI Acceleration**: 
   When initializing the ONNX session, explicitly enable the NNAPI provider for NPU/DSP execution on supported devices (Qualcomm Spectra, Google Tensor). This can reduce latency by up to 60%.
   
2. **Thread Management**:
   Set `num_threads` in the `OfflineTtsConfig` based on the device's high-performance core count. For modern ARM64 chips (Cortex-X/A7xx), 4 threads is usually the sweet spot. Avoid using all cores to prevent UI jank.

3. **Memory Mapped Models**:
   Instead of copying models from assets to internal storage (which consumes 2x disk space), use `AssetFileDescriptor` to memory-map the ONNX model files directly if the ONNX Runtime version supports file descriptor inputs.

4. **Quantization**:
   Use `int8` quantized models for the Speaker Encoder and VITS models. This drastically reduces the memory footprint and increases bandwidth efficiency on mobile GPUs.

## Project Structure
- `app/src/main/kotlin/com/sherpa/tts/TTSManager.kt`: The core AI engine lifecycle.
- `app/src/main/kotlin/com/sherpa/tts/VoiceSynthesizer.kt`: The audio output driver.
- `app/src/main/kotlin/com/sherpa/tts/MainActivity.kt`: Jetpack Compose UI Dashboard.

## Model Requirements
Place the following files in `app/src/main/assets/`:
- `vits-vctk.onnx` (or ZipVoice variant)
- `lexicon.txt`
- `tokens.txt`
- `speaker_encoder.onnx` (for cloning)
