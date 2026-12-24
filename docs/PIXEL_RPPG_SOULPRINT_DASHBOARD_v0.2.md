# Pixel 10 Pro rPPG and Soulprint dashboard — v0.2

## Delivered in this branch

- A refreshed Heartcore Soulprint dashboard for the Pixel client.
- Explicit user-started camera session and Android CAMERA permission.
- CameraX image-analysis pipeline that samples the central red-channel signal in memory, estimates pulse intervals, and reports a provisional BPM only when its basic signal checks pass.
- Stop control that releases the camera and turns off the session.
- Health Connect permission request UI for heart rate, steps, sleep, and total-calorie records.
- Read-only latest 24-hour heart-rate lookup after permission is granted.
- Separate UI states for camera estimate vs. stored Health Connect record.
- Local-first AI-twin and data-stream status, with cloud sync explicitly shown as not connected.

## rPPG limitations

This is an experimental camera PPG prototype, not a validated rPPG system or medical device. It uses the rear camera/flash and requires the owner to place a fingertip over the lens and remain still. Results can be wrong due to motion, pressure, temperature, lighting, skin perfusion, device variation, and camera pipeline behavior. It must not be used for diagnosis, emergency decisions, or treatment. The Pixel 10 Pro must be physically tested and the algorithm validated against a reference pulse sensor before treating its estimates as reliable.

## Privacy and execution

- No camera frames are saved or transmitted by this implementation.
- The camera starts only after the user taps Start and grants CAMERA permission.
- Health Connect is read-only and requires its own granular permission screen.
- No background camera capture, hidden collection, cloud upload, or global server connection is implemented.
- The AI-twin UI does not claim that external agents have received personal signals.

## Verification still required

- Android CI build and unit tests for this branch.
- Install and camera/torch behavior on a physical Pixel 10 Pro.
- Compare rPPG against a reference pulse sensor across varied conditions.
- Validate Health Connect permissions and real records on the device.
- Security/privacy review before any cloud sync or external AI data sharing.
