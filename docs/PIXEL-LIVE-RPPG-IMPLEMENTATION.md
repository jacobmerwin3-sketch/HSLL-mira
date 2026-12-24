# Pixel Live rPPG — implementation and device-validation contract

**Status:** implementation specification; not evidence of a working sensor session. Physical Pixel 10 Pro validation is required.

## Goal
Deliver an opt-in, on-device remote photoplethysmography (rPPG) measurement using the Pixel rear camera and flash where supported. The first release estimates pulse rate from a fingertip video signal. It does not claim clinical diagnosis, blood pressure, SpO2, or a generalized biological/ metaphysical energy measurement.

## User flow
1. User opens HSLL Pulse and explicitly starts a measurement.
2. Explain camera/flash use, processing, data retention and sharing before the first session.
3. Request camera permission only at the point of use.
4. Start a CameraX Preview + ImageAnalysis session in the foreground. Keep the preview visible and Android privacy indicator active.
5. Guide the user to cover the rear camera lens gently with a fingertip; use flash/torch only if device capability and thermal limits allow it.
6. Capture a short calibration interval; reject frames with saturation, low brightness, clipping, motion, unstable exposure, or inconsistent sampling.
7. Extract a robust red-channel (and optionally green-channel) ROI statistic per frame. Timestamp each sample using monotonic frame timestamps. Do not save raw frames.
8. Detrend and band-pass filter the scalar signal within a physiologically plausible pulse band; estimate periodicity using autocorrelation/FFT plus peak consistency. Require multiple stable windows.
9. Report BPM only when quality gates pass. Otherwise show “measurement unavailable — adjust finger/lighting and retry.”
10. Stop camera/torch immediately on user stop, lifecycle loss, permission revocation, or thermal/error condition.
11. Keep the waveform local by default. Upload only an explicitly authorized summary (BPM, quality score, measurement timestamps, algorithm version, source/device provenance) through HSLL/HSE. Raw frames and raw waveform are not uploaded by default.

## Signal and quality requirements
- Use CameraX ImageAnalysis with backpressure strategy KEEP_ONLY_LATEST; process off the UI thread.
- Handle YUV_420_888 planes/rowStride/pixelStride correctly; do not assume contiguous RGB bytes.
- Lock or monitor exposure/white balance where supported; document device-specific behavior.
- Normalize against slow illumination drift; reject near-clipped or near-black ROI samples.
- Use monotonic timestamps and resample only with an explicit method if frame cadence is irregular.
- Filter with a documented, tested bandpass (initial research range 0.7–3.5 Hz, configurable after validation).
- Require a stable estimate across consecutive windows; expose signal-quality state separately from BPM.
- No BPM result from synthetic fixtures may be represented as a live reading.

## Data contract
A successful measurement summary contains:
- measurement_id, source = pixel_camera_rppg
- bpm_estimate, bpm_unit = beats/minute
- quality_score and quality_state (GOOD / WEAK / INVALID)
- started_at, ended_at, algorithm_version
- device model and app build version
- consent grant reference and local-processing indicator
- live_vs_test = LIVE only after physical device capture; TEST for fixtures

Never store raw camera frames. Do not infer stress, emotion, identity, disease, blood pressure, or oxygen saturation from this signal.

## Privacy and safety
- Camera access is foreground, user-started, visible, and immediately stoppable. No always-on background camera.
- No audio permission is needed for rPPG.
- No camera frames or waveform leave the device by default.
- Separate consent is required to transmit summary metrics to HSLL and separate scopes for any AI agent.
- Provide clear delete/export controls for stored summaries.
- Display a non-medical-use notice and advise against relying on the estimate for medical decisions.
- Stop torch use on overheating, app backgrounding, permission loss, or explicit stop.

## Validation plan
1. Unit tests for YUV ROI extraction, timestamps, filtering, peak detection, quality gates, and missing/irregular frames.
2. Synthetic waveform tests with known rates, noise, drift, motion artefacts, clipping and dropped frames. Mark all fixtures TEST.
3. Android instrumentation tests for permission denial/revocation, lifecycle stop, camera unavailable, torch unavailable, and thermal/error paths.
4. Physical Pixel 10 Pro test with explicit user-started camera session. Compare repeated estimates against a suitable independent pulse reference; record error, repeatability and failure rate. Do not claim accuracy from one trial.
5. Verify network inspection shows no raw frames/waveform transmitted; only user-authorized summary fields may leave the device.
6. Verify stop control ends camera and torch promptly.

## Definition of done
- Builds and unit/instrumentation tests pass in CI.
- Pixel 10 Pro physical capture validated and evidence recorded.
- Quality gate correctly rejects poor signals rather than outputting fabricated BPM.
- Camera is never silently started or kept active in background.
- No cloud upload without a separate, revocable consent grant.
- UI labels estimates as non-diagnostic and shows signal quality and provenance.
